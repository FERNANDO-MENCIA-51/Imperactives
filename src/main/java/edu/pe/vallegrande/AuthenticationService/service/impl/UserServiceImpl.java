package edu.pe.vallegrande.AuthenticationService.service.impl;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import edu.pe.vallegrande.AuthenticationService.dto.UserCreateRequestDto;
import edu.pe.vallegrande.AuthenticationService.dto.UserResponseDto;
import edu.pe.vallegrande.AuthenticationService.dto.UserUpdateRequestDto;
import edu.pe.vallegrande.AuthenticationService.exception.DuplicateResourceException;
import edu.pe.vallegrande.AuthenticationService.exception.ResourceNotFoundException;
import edu.pe.vallegrande.AuthenticationService.model.User;
import edu.pe.vallegrande.AuthenticationService.repository.UserRepository;
import edu.pe.vallegrande.AuthenticationService.service.UserService;
import edu.pe.vallegrande.AuthenticationService.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Implementación del servicio para la gestión de usuarios
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final org.springframework.security.crypto.password.PasswordEncoder passwordEncoder;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public Mono<UserResponseDto> createUser(UserCreateRequestDto userCreateRequestDto) {
        log.info("Creando nuevo usuario: {}", userCreateRequestDto.getUsername());

        return userRepository.existsByUsername(userCreateRequestDto.getUsername())
                .flatMap(exists -> {
                    if (exists) {
                        return Mono.error(new DuplicateResourceException(
                                "Ya existe un usuario con el username: " + userCreateRequestDto.getUsername()));
                    }
                    return Mono.just(exists);
                })
                .then(Mono.zip(
                        edu.pe.vallegrande.AuthenticationService.security.SecurityUtils.getCurrentUserId()
                                .defaultIfEmpty(UUID.fromString("00000000-0000-0000-0000-000000000000")),
                        edu.pe.vallegrande.AuthenticationService.security.SecurityUtils.getCurrentUserMunicipalCode()
                                .defaultIfEmpty(UUID.fromString("00000000-0000-0000-0000-000000000000"))))
                .map(tuple -> {
                    UUID currentUserId = tuple.getT1();
                    UUID municipalCode = tuple.getT2();

                    // Convertir Map a String para almacenar en la base de datos
                    String preferencesAsString = convertMapToString(userCreateRequestDto.getPreferences());

                    User user = User.builder()
                            .username(userCreateRequestDto.getUsername())
                            .passwordHash(hashPassword(userCreateRequestDto.getPassword()))
                            .personId(userCreateRequestDto.getPersonId())
                            .areaId(userCreateRequestDto.getAreaId())
                            .positionId(userCreateRequestDto.getPositionId())
                            .directManagerId(userCreateRequestDto.getDirectManagerId())
                            .municipalCode(municipalCode) // ✅ Automático del usuario logueado
                            .status(userCreateRequestDto.getStatus() != null ? userCreateRequestDto.getStatus()
                                    : "ACTIVE")
                            .loginAttempts(0)
                            .preferences(preferencesAsString)
                            .createdBy(currentUserId) // ✅ Automático del usuario logueado
                            .createdAt(LocalDateTime.now())
                            .updatedAt(LocalDateTime.now())
                            .version(1)
                            .build();

                    return user;
                })
                .flatMap(userRepository::save)
                .map(this::mapToResponseDto)
                .doOnSuccess(user -> log.info("Usuario creado exitosamente: {}", user.getUsername()))
                .doOnError(error -> log.error("Error al crear usuario: {}", error.getMessage()));
    }

    @Override
    public Flux<UserResponseDto> getAllUsers(String status, UUID areaId, UUID positionId, UUID managerId) {
        log.info("Obteniendo usuarios con filtros - status: {}, area: {}, position: {}, manager: {}",
                status, areaId, positionId, managerId);

        Flux<edu.pe.vallegrande.AuthenticationService.model.User> users = userRepository.findAll();

        // Aplicar filtros si están presentes
        if (status != null && !status.isEmpty()) {
            users = users.filter(user -> status.equalsIgnoreCase(user.getStatus()));
        }
        if (areaId != null) {
            users = users.filter(user -> areaId.equals(user.getAreaId()));
        }
        if (positionId != null) {
            users = users.filter(user -> positionId.equals(user.getPositionId()));
        }
        if (managerId != null) {
            users = users.filter(user -> managerId.equals(user.getDirectManagerId()));
        }

        return users.map(this::mapToResponseDto);
    }

    @Override
    public Mono<UserResponseDto> getUserById(UUID id) {
        log.info("Obteniendo usuario por ID: {}", id);
        return userRepository.findById(id)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("Usuario no encontrado con ID: " + id)))
                .map(this::mapToResponseDto);
    }

    @Override
    public Mono<UserResponseDto> getUserByUsername(String username) {
        log.info("Obteniendo usuario por username: {}", username);
        return userRepository.findByUsername(username)
                .switchIfEmpty(
                        Mono.error(new ResourceNotFoundException("Usuario no encontrado con username: " + username)))
                .map(this::mapToResponseDto);
    }

    @Override
    public Mono<UserResponseDto> updateUser(UUID id, UserUpdateRequestDto userUpdateRequestDto) {
        log.info("Actualizando usuario con ID: {}", id);
        log.debug("Datos recibidos: username={}, personId={}, areaId={}, positionId={}, directManagerId={}, status={}",
                userUpdateRequestDto.getUsername(),
                userUpdateRequestDto.getPersonId(),
                userUpdateRequestDto.getAreaId(),
                userUpdateRequestDto.getPositionId(),
                userUpdateRequestDto.getDirectManagerId(),
                userUpdateRequestDto.getStatus());

        return userRepository.findById(id)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("Usuario no encontrado con ID: " + id)))
                .flatMap(existingUser -> {
                    // Verificar si el username ya existe en otro usuario
                    if (!existingUser.getUsername().equals(userUpdateRequestDto.getUsername())) {
                        return userRepository.existsByUsernameAndIdNot(userUpdateRequestDto.getUsername(), id)
                                .flatMap(exists -> {
                                    if (exists) {
                                        return Mono.error(
                                                new DuplicateResourceException("Ya existe un usuario con el username: "
                                                        + userUpdateRequestDto.getUsername()));
                                    }
                                    return Mono.just(existingUser);
                                });
                    }
                    return Mono.just(existingUser);
                })
                .flatMap(existingUser -> edu.pe.vallegrande.AuthenticationService.security.SecurityUtils
                        .getCurrentUserId()
                        .defaultIfEmpty(existingUser.getUpdatedBy() != null ? existingUser.getUpdatedBy()
                                : UUID.fromString("00000000-0000-0000-0000-000000000000")) // Fallback seguro
                        .map(currentUserId -> {
                            // Convertir Map a String para almacenar en la base de datos
                            String preferencesAsString = userUpdateRequestDto.getPreferences() != null
                                    ? convertMapToString(userUpdateRequestDto.getPreferences())
                                    : existingUser.getPreferences();

                            // Validar campos obligatorios
                            if (userUpdateRequestDto.getUsername() == null
                                    || userUpdateRequestDto.getUsername().trim().isEmpty()) {
                                throw new IllegalArgumentException("El username es obligatorio");
                            }
                            if (userUpdateRequestDto.getPersonId() == null) {
                                throw new IllegalArgumentException("El personId es obligatorio");
                            }

                            User updatedUser = User.builder()
                                    .id(existingUser.getId())
                                    .username(userUpdateRequestDto.getUsername().trim())
                                    .passwordHash(
                                            userUpdateRequestDto.getPassword() != null
                                                    && !userUpdateRequestDto.getPassword().trim().isEmpty()
                                                            ? hashPassword(userUpdateRequestDto.getPassword())
                                                            : existingUser.getPasswordHash())
                                    .personId(userUpdateRequestDto.getPersonId())
                                    .areaId(userUpdateRequestDto.getAreaId())
                                    .positionId(userUpdateRequestDto.getPositionId())
                                    .directManagerId(userUpdateRequestDto.getDirectManagerId())
                                    .municipalCode(existingUser.getMunicipalCode()) // ✅ Mantener el original
                                    .status(userUpdateRequestDto.getStatus() != null ? userUpdateRequestDto.getStatus()
                                            : existingUser.getStatus())
                                    .lastLogin(existingUser.getLastLogin())
                                    .loginAttempts(
                                            existingUser.getLoginAttempts() != null ? existingUser.getLoginAttempts()
                                                    : 0)
                                    .blockedUntil(existingUser.getBlockedUntil())
                                    .preferences(preferencesAsString != null ? preferencesAsString : "{}")
                                    .createdBy(existingUser.getCreatedBy())
                                    .createdAt(existingUser.getCreatedAt())
                                    .updatedBy(currentUserId) // ✅ Automático del usuario logueado
                                    .updatedAt(LocalDateTime.now())
                                    .version(existingUser.getVersion() != null ? existingUser.getVersion() + 1 : 1)
                                    .build();

                            return updatedUser;
                        }))
                .flatMap(userRepository::save)
                .map(this::mapToResponseDto)
                .doOnSuccess(user -> log.info("Usuario actualizado exitosamente: {}", user.getUsername()))
                .doOnError(error -> {
                    log.error("Error al actualizar usuario con ID {}: {}", id, error.getMessage(), error);
                    if (error instanceof NullPointerException) {
                        log.error("NullPointerException detectado - Stack trace:", error);
                    }
                });
    }

    @Override
    public Mono<Void> deleteUser(UUID id, UUID updatedBy) {
        log.info("Eliminando usuario con ID: {}", id);
        return userRepository.updateStatus(id, "INACTIVE", updatedBy)
                .then();
    }

    @Override
    public Mono<UserResponseDto> restoreUser(UUID id, UUID updatedBy) {
        log.info("Restaurando usuario con ID: {}", id);
        return userRepository.updateStatus(id, "ACTIVE", updatedBy)
                .then(userRepository.findById(id))
                .map(this::mapToResponseDto);
    }

    @Override
    public Mono<UserResponseDto> suspendUser(UUID id, edu.pe.vallegrande.AuthenticationService.dto.SuspendUserRequestDto request) {
        log.info("Suspendiendo usuario con ID: {} hasta: {}", id, request.getSuspensionEnd());
        
        return Mono.zip(
                SecurityUtils.getCurrentUserId()
                        .defaultIfEmpty(UUID.fromString("00000000-0000-0000-0000-000000000000")),
                userRepository.findById(id)
                        .switchIfEmpty(Mono.error(new ResourceNotFoundException("Usuario no encontrado con ID: " + id))))
                .flatMap(tuple -> {
                    UUID suspendedBy = tuple.getT1();
                    User user = tuple.getT2();
                    
                    user.setStatus("SUSPENDED");
                    user.setSuspensionReason(request.getReason());
                    user.setSuspensionStart(LocalDateTime.now());
                    user.setSuspensionEnd(request.getSuspensionEnd());
                    user.setSuspendedBy(suspendedBy);
                    user.setUpdatedAt(LocalDateTime.now());
                    
                    return userRepository.save(user);
                })
                .map(this::mapToResponseDto)
                .doOnSuccess(user -> log.info("Usuario suspendido exitosamente: {}", user.getUsername()));
    }

    @Override
    public Mono<UserResponseDto> blockUser(UUID id, edu.pe.vallegrande.AuthenticationService.dto.BlockUserRequestDto request) {
        log.info("Bloqueando usuario con ID: {}", id);
        
        return userRepository.findById(id)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("Usuario no encontrado con ID: " + id)))
                .flatMap(user -> {
                    LocalDateTime blockedUntil = request.getBlockedUntil() != null 
                        ? request.getBlockedUntil()
                        : LocalDateTime.now().plusHours(request.getDurationHours() != null 
                            ? request.getDurationHours() : 24);
                    
                    user.setBlockReason(request.getReason());
                    user.setBlockStart(LocalDateTime.now());
                    user.setBlockedUntil(blockedUntil);
                    user.setUpdatedAt(LocalDateTime.now());
                    
                    return userRepository.save(user);
                })
                .map(this::mapToResponseDto)
                .doOnSuccess(user -> log.info("Usuario bloqueado exitosamente: {}", user.getUsername()));
    }

    @Override
    public Mono<UserResponseDto> unblockUser(UUID id) {
        log.info("Desbloqueando usuario con ID: {}", id);
        return userRepository.unblockUser(id)
                .then(userRepository.findById(id))
                .map(this::mapToResponseDto);
    }

    @Override
    public Flux<UserResponseDto> getBlockedUsers() {
        log.info("Obteniendo todos los usuarios bloqueados");
        LocalDateTime now = LocalDateTime.now();
        
        return userRepository.findAll()
                .filter(user -> user.getBlockedUntil() != null && user.getBlockedUntil().isAfter(now))
                .map(this::mapToResponseDto)
                .doOnComplete(() -> log.info("Consulta de usuarios bloqueados completada"));
    }

    @Override
    public Mono<Boolean> existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }

    @Override
    public Mono<Void> updateLastLogin(UUID id) {
        return userRepository.updateLastLogin(id, LocalDateTime.now())
                .then();
    }

    @Override
    public Mono<Void> incrementLoginAttempts(UUID id) {
        return userRepository.incrementLoginAttempts(id)
                .then();
    }

    /**
     * Hash de password usando BCrypt
     */
    private String hashPassword(String password) {
        return passwordEncoder.encode(password);
    }

    /**
     * Convertir Map<String, Object> a String
     */
    private String convertMapToString(Map<String, Object> map) {
        if (map == null) {
            return "{}";
        }
        try {
            return objectMapper.writeValueAsString(map);
        } catch (Exception e) {
            log.error("Error convirtiendo Map a String: {}", e.getMessage());
            return "{}";
        }
    }

    /**
     * Convertir String a Map<String, Object>
     */
    private Map<String, Object> convertStringToMap(String str) {
        if (str == null || str.isEmpty()) {
            return new HashMap<>();
        }
        try {
            return objectMapper.readValue(str, new TypeReference<Map<String, Object>>() {
            });
        } catch (Exception e) {
            log.error("Error convirtiendo String a Map: {}", e.getMessage());
            return new HashMap<>();
        }
    }

    /**
     * Mapea una entidad User a UserResponseDto
     */
    private UserResponseDto mapToResponseDto(User user) {
        return UserResponseDto.builder()
                .id(user.getId())
                .username(user.getUsername())
                .personId(user.getPersonId())
                .areaId(user.getAreaId())
                .positionId(user.getPositionId())
                .directManagerId(user.getDirectManagerId())
                .municipalCode(user.getMunicipalCode())
                .status(user.getStatus())
                .lastLogin(user.getLastLogin())
                .loginAttempts(user.getLoginAttempts())
                .blockedUntil(user.getBlockedUntil())
                .blockReason(user.getBlockReason())
                .blockStart(user.getBlockStart())
                .suspensionReason(user.getSuspensionReason())
                .suspensionStart(user.getSuspensionStart())
                .suspensionEnd(user.getSuspensionEnd())
                .suspendedBy(user.getSuspendedBy())
                .preferences(convertStringToMap(user.getPreferences()))
                .createdBy(user.getCreatedBy())
                .createdAt(user.getCreatedAt())
                .updatedBy(user.getUpdatedBy())
                .updatedAt(user.getUpdatedAt())
                .version(user.getVersion())
                .build();
    }
}