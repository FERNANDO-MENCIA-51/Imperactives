package edu.pe.vallegrande.AuthenticationService.service.impl;

import edu.pe.vallegrande.AuthenticationService.dto.LoginRequestDto;
import edu.pe.vallegrande.AuthenticationService.dto.LoginResponseDto;
import edu.pe.vallegrande.AuthenticationService.dto.RefreshTokenRequestDto;
import edu.pe.vallegrande.AuthenticationService.dto.TokenResponseDto;
import edu.pe.vallegrande.AuthenticationService.exception.ResourceNotFoundException;
import edu.pe.vallegrande.AuthenticationService.model.User;
import edu.pe.vallegrande.AuthenticationService.repository.UserRepository;
import edu.pe.vallegrande.AuthenticationService.repository.UserRoleRepository;
import edu.pe.vallegrande.AuthenticationService.repository.RoleRepository;
import edu.pe.vallegrande.AuthenticationService.service.AuthService;
import edu.pe.vallegrande.AuthenticationService.service.JwtService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.publisher.Flux;

import edu.pe.vallegrande.AuthenticationService.util.DateTimeUtil;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Implementación del servicio de autenticación
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final UserRoleRepository userRoleRepository;
    private final RoleRepository roleRepository;
    private final JwtService jwtService;
    private final org.springframework.security.crypto.password.PasswordEncoder passwordEncoder;

    // Set para almacenar tokens invalidados (en producción usar Redis)
    private final Set<String> blacklistedTokens = new HashSet<>();

    @Override
    public Mono<LoginResponseDto> login(LoginRequestDto loginRequest) {
        log.info("Intento de login para usuario: {}", loginRequest.getUsername());

        return userRepository.findByUsername(loginRequest.getUsername())
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("Usuario no encontrado")))
                .flatMap(user -> {
                    // Validar password
                    if (!validatePassword(loginRequest.getPassword(), user.getPasswordHash())) {
                        return incrementLoginAttempts(user)
                                .then(Mono.error(new RuntimeException("Credenciales inválidas")));
                    }

                    // Verificar si está bloqueado
                    if (user.getBlockedUntil() != null) {
                        LocalDateTime now = DateTimeUtil.nowInPeru();
                        log.info("🔍 Verificando bloqueo - Usuario: {}, BlockedUntil: {}, Now: {}, Diferencia: {} minutos", 
                            user.getUsername(), 
                            user.getBlockedUntil(), 
                            now,
                            DateTimeUtil.minutesBetween(now, user.getBlockedUntil()));
                        
                        if (user.getBlockedUntil().isAfter(now)) {
                            // Aún está bloqueado
                            String blockMessage = "Usuario bloqueado hasta: " + DateTimeUtil.formatForDisplay(user.getBlockedUntil());
                            if (user.getBlockReason() != null) {
                                blockMessage += ". Motivo: " + user.getBlockReason();
                            }
                            log.warn("❌ Usuario {} aún bloqueado. Expira en {} minutos", 
                                user.getUsername(), 
                                DateTimeUtil.minutesBetween(now, user.getBlockedUntil()));
                            return Mono.error(new RuntimeException(blockMessage));
                        } else {
                            // El bloqueo ya expiró, desbloquearlo automáticamente
                            log.info("✅ Desbloqueando automáticamente usuario: {} (expiró hace {} minutos)", 
                                user.getUsername(),
                                DateTimeUtil.minutesBetween(user.getBlockedUntil(), now));
                            return userRepository.unblockUser(user.getId())
                                    .then(userRepository.findById(user.getId()))
                                    .flatMap(this::validateUserStatusAndLogin);
                        }
                    }

                    // Continuar con validaciones normales
                    return validateUserStatusAndLogin(user);
                })
                .doOnSuccess(response -> log.info("Login exitoso para usuario: {}", loginRequest.getUsername()))
                .doOnError(error -> log.error("Error en login para usuario {}: {}", loginRequest.getUsername(),
                        error.getMessage()));
    }

    /**
     * Validar estado del usuario y procesar login
     */
    private Mono<LoginResponseDto> validateUserStatusAndLogin(User user) {
        // Verificar si está suspendido
        if ("SUSPENDED".equals(user.getStatus())) {
            String suspensionMessage = "Usuario suspendido";
            if (user.getSuspensionEnd() != null) {
                suspensionMessage += " hasta: " + user.getSuspensionEnd();
            }
            if (user.getSuspensionReason() != null) {
                suspensionMessage += ". Motivo: " + user.getSuspensionReason();
            }
            return Mono.error(new RuntimeException(suspensionMessage));
        }

        // Validar estado del usuario
        if (!"ACTIVE".equals(user.getStatus())) {
            return Mono.error(new RuntimeException("Usuario inactivo"));
        }

        // Login exitoso
        return processSuccessfulLogin(user);
    }

    @Override
    public Mono<Void> logout(String token) {
        log.info("Cerrando sesión");

        // Agregar token a la blacklist
        blacklistedTokens.add(token);

        return Mono.<Void>empty()
                .doOnSuccess(unused -> log.info("Sesión cerrada exitosamente"));
    }

    @Override
    public Mono<TokenResponseDto> refreshToken(RefreshTokenRequestDto refreshRequest) {
        log.info("Renovando token");

        // Validar token de forma síncrona
        if (!jwtService.validateToken(refreshRequest.getRefreshToken())) {
            return Mono.error(new RuntimeException("Refresh token inválido"));
        }

        // Verificar que no esté en blacklist
        if (blacklistedTokens.contains(refreshRequest.getRefreshToken())) {
            return Mono.error(new RuntimeException("Token invalidado"));
        }

        // Extraer username del token
        String username = jwtService.extractUsername(refreshRequest.getRefreshToken());
        if (username == null) {
            return Mono.error(new RuntimeException("No se pudo extraer username del token"));
        }

        return userRepository.findByUsername(username)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("Usuario no encontrado")))
                .flatMap(user -> {
                    // Validar que el usuario siga activo
                    if (!"ACTIVE".equals(user.getStatus())) {
                        return Mono.error(new RuntimeException("Usuario inactivo"));
                    }

                    // Obtener roles reales del usuario
                    return getUserRoles(user.getId())
                            .collectList()
                            .flatMap(roles -> {
                                // Generar nuevos tokens
                                List<String> roleNames = roles.stream()
                                        .map(role -> role.getName())
                                        .collect(Collectors.toList());

                                String newAccessToken = jwtService.generateAccessToken(user.getId(), user.getUsername(),
                                        user.getMunicipalCode(), roleNames);
                                String newRefreshToken = jwtService.generateRefreshToken(user.getId(),
                                        user.getUsername(), user.getMunicipalCode());

                                // Invalidar el refresh token anterior
                                blacklistedTokens.add(refreshRequest.getRefreshToken());

                                return Mono.just(TokenResponseDto.builder()
                                        .accessToken(newAccessToken)
                                        .refreshToken(newRefreshToken)
                                        .tokenType("Bearer")
                                        .expiresIn(3600L) // 1 hora
                                        .build());
                            });
                })
                .doOnSuccess(response -> log.info("Token renovado exitosamente"));
    }

    @Override
    public Mono<Boolean> validateToken(String token) {
        // Verificar blacklist
        if (blacklistedTokens.contains(token)) {
            return Mono.just(false);
        }

        // Validar token de forma síncrona y envolver en Mono
        return Mono.just(jwtService.validateToken(token));
    }

    /**
     * Procesar login exitoso
     */
    private Mono<LoginResponseDto> processSuccessfulLogin(User user) {
        // Actualizar último login y resetear intentos
        return userRepository.updateLastLogin(user.getId(), DateTimeUtil.nowInPeru())
                .then(Mono.defer(() -> getUserRoles(user.getId()).collectList()))
                .flatMap(roles -> {
                    // Obtener nombres de roles
                    List<String> roleNames = roles.stream()
                            .map(role -> role.getName())
                            .collect(Collectors.toList());

                    // Generar tokens
                    String accessToken = jwtService.generateAccessToken(user.getId(), user.getUsername(), user.getMunicipalCode(), roleNames);
                    String refreshToken = jwtService.generateRefreshToken(user.getId(), user.getUsername(), user.getMunicipalCode());

                    return Mono.just(LoginResponseDto.builder()
                            .accessToken(accessToken)
                            .refreshToken(refreshToken)
                            .tokenType("Bearer")
                            .expiresIn(3600L) // 1 hora
                            .userId(user.getId())
                            .username(user.getUsername())
                            .municipalCode(user.getMunicipalCode()) // Código de municipalidad
                            .status(user.getStatus())
                            .roles(roleNames)
                            .loginTime(DateTimeUtil.nowInPeru())
                            .build());
                });
    }

    /**
     * Obtener roles de un usuario
     */
    private Flux<edu.pe.vallegrande.AuthenticationService.model.Role> getUserRoles(UUID userId) {
        return userRoleRepository.findByUserIdAndActiveTrue(userId)
                .flatMap(userRole -> roleRepository.findById(userRole.getRoleId()))
                .filter(role -> role.getActive() != null && role.getActive());
    }

    /**
     * Incrementar intentos de login fallidos y bloquear si supera el límite
     */
    private Mono<Void> incrementLoginAttempts(User user) {
        return userRepository.incrementLoginAttempts(user.getId())
                .then(userRepository.findById(user.getId()))
                .flatMap(updatedUser -> {
                    // Si supera 3 intentos, bloquear por 24 horas
                    if (updatedUser.getLoginAttempts() != null && updatedUser.getLoginAttempts() >= 3) {
                        LocalDateTime now = DateTimeUtil.nowInPeru();
                        LocalDateTime blockedUntil = DateTimeUtil.addHours(now, 24);
                        String blockReason = "Cuenta bloqueada por 3 intentos fallidos de inicio de sesión";
                        
                        log.warn("⚠️ Usuario {} bloqueado por {} intentos fallidos", 
                            updatedUser.getUsername(), updatedUser.getLoginAttempts());
                        log.warn("🕐 Hora actual (Perú): {}", DateTimeUtil.formatForDisplay(now));
                        log.warn("🔒 Bloqueado hasta: {}", DateTimeUtil.formatForDisplay(blockedUntil));
                        log.warn("⏱️ Duración: 24 horas");
                        
                        // Actualizar campos de bloqueo
                        updatedUser.setBlockedUntil(blockedUntil);
                        updatedUser.setBlockReason(blockReason);
                        updatedUser.setBlockStart(now);
                        updatedUser.setUpdatedAt(now);
                        
                        return userRepository.save(updatedUser).then();
                    }
                    return Mono.empty();
                })
                .then();
    }

    /**
     * Validar password usando BCrypt
     */
    private boolean validatePassword(String rawPassword, String hashedPassword) {
        return passwordEncoder.matches(rawPassword, hashedPassword);
    }
}