package edu.pe.vallegrande.AuthenticationService.controller;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import edu.pe.vallegrande.AuthenticationService.dto.UserCreateRequestDto;
import edu.pe.vallegrande.AuthenticationService.dto.UserResponseDto;
import edu.pe.vallegrande.AuthenticationService.dto.UserUpdateRequestDto;
import edu.pe.vallegrande.AuthenticationService.service.UserService;
import edu.pe.vallegrande.AuthenticationService.util.DateTimeUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Controlador REST para la gestión de usuarios
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Tag(name = "Users", description = "API para la gestión de usuarios del sistema")
public class UserController {

        private final UserService userService;

        @Operation(summary = "Crear un nuevo usuario")
        @ApiResponses(value = {
                        @ApiResponse(responseCode = "201", description = "Usuario creado exitosamente"),
                        @ApiResponse(responseCode = "409", description = "Ya existe un usuario con ese username")
        })
        @PostMapping
        public Mono<ResponseEntity<UserResponseDto>> createUser(
                        @jakarta.validation.Valid @RequestBody UserCreateRequestDto userCreateRequestDto) {
                log.info("Solicitud para crear usuario: {}", userCreateRequestDto.getUsername());
                return userService.createUser(userCreateRequestDto)
                                .map(user -> ResponseEntity.status(HttpStatus.CREATED).body(user));
        }

        @Operation(summary = "Obtener todos los usuarios con filtros opcionales", description = "Permite filtrar por status (ACTIVE/INACTIVE/SUSPENDED), área, posición, manager o usuarios bloqueados")
        @GetMapping
        public Flux<UserResponseDto> getAllUsers(
                        @Parameter(description = "Filtrar por status (ACTIVE, INACTIVE, SUSPENDED)") @RequestParam(required = false) String status,
                        @Parameter(description = "Filtrar por área") @RequestParam(required = false) UUID areaId,
                        @Parameter(description = "Filtrar por posición") @RequestParam(required = false) UUID positionId,
                        @Parameter(description = "Filtrar por manager") @RequestParam(required = false) UUID managerId,
                        @Parameter(description = "Filtrar solo usuarios bloqueados (true/false)") @RequestParam(required = false) Boolean blocked,
                        @Parameter(description = "Número de página (opcional)") @RequestParam(required = false) Integer page,
                        @Parameter(description = "Tamaño de página (opcional)") @RequestParam(required = false) Integer size) {
                log.info("Solicitud para obtener usuarios - status: {}, area: {}, position: {}, manager: {}, blocked: {}",
                                status, areaId, positionId, managerId, blocked);

                Flux<UserResponseDto> users = userService.getAllUsers(status, areaId, positionId, managerId);

                // Filtrar usuarios bloqueados si se especifica
                if (blocked != null && blocked) {
                        users = users.filter(user -> user.getBlockedUntil() != null && 
                                        DateTimeUtil.isFuture(user.getBlockedUntil()));
                }

                // Aplicar paginación si se especifica
                if (page != null && size != null) {
                        users = users.skip((long) page * size).take(size);
                }

                return users;
        }

        @Operation(summary = "Obtener usuario por ID")
        @ApiResponses(value = {
                        @ApiResponse(responseCode = "200", description = "Usuario encontrado"),
                        @ApiResponse(responseCode = "404", description = "Usuario no encontrado")
        })
        @GetMapping("/{id}")
        public Mono<ResponseEntity<UserResponseDto>> getUserById(
                        @Parameter(description = "ID del usuario") @PathVariable UUID id) {
                log.info("Solicitud para obtener usuario por ID: {}", id);
                return userService.getUserById(id)
                                .map(user -> ResponseEntity.ok(user));
        }

        @Operation(summary = "Obtener usuario por username")
        @GetMapping("/username/{username}")
        public Mono<ResponseEntity<UserResponseDto>> getUserByUsername(
                        @Parameter(description = "Username del usuario") @PathVariable String username) {
                log.info("Solicitud para obtener usuario por username: {}", username);
                return userService.getUserByUsername(username)
                                .map(user -> ResponseEntity.ok(user));
        }

        @Operation(summary = "Actualizar un usuario")
        @PutMapping("/{id}")
        public Mono<ResponseEntity<UserResponseDto>> updateUser(
                        @Parameter(description = "ID del usuario") @PathVariable UUID id,
                        @jakarta.validation.Valid @RequestBody UserUpdateRequestDto userUpdateRequestDto) {
                log.info("Solicitud para actualizar usuario con ID: {}", id);
                return userService.updateUser(id, userUpdateRequestDto)
                                .map(user -> ResponseEntity.ok(user));
        }

        @Operation(summary = "Eliminar un usuario (eliminación lógica)")
        @DeleteMapping("/{id}")
        public Mono<ResponseEntity<Void>> deleteUser(
                        @Parameter(description = "ID del usuario") @PathVariable UUID id,
                        @Parameter(description = "ID del usuario que hace la eliminación") @RequestParam UUID updatedBy) {
                log.info("Solicitud para eliminar usuario con ID: {}", id);
                return userService.deleteUser(id, updatedBy)
                                .then(Mono.just(ResponseEntity.noContent().<Void>build()));
        }

        @Operation(summary = "Restaurar un usuario eliminado")
        @PatchMapping("/{id}/restore")
        public Mono<ResponseEntity<UserResponseDto>> restoreUser(
                        @Parameter(description = "ID del usuario") @PathVariable UUID id,
                        @Parameter(description = "ID del usuario que hace la restauración") @RequestParam UUID updatedBy) {
                log.info("Solicitud para restaurar usuario con ID: {}", id);
                return userService.restoreUser(id, updatedBy)
                                .map(user -> ResponseEntity.ok(user));
        }

        @Operation(summary = "Suspender un usuario con motivo y fecha")
        @PatchMapping("/{id}/suspend")
        public Mono<ResponseEntity<UserResponseDto>> suspendUser(
                        @Parameter(description = "ID del usuario") @PathVariable UUID id,
                        @jakarta.validation.Valid @RequestBody edu.pe.vallegrande.AuthenticationService.dto.SuspendUserRequestDto request) {
                log.info("Solicitud para suspender usuario con ID: {}", id);
                return userService.suspendUser(id, request)
                                .map(user -> ResponseEntity.ok(user));
        }

        @Operation(summary = "Bloquear usuario temporalmente con motivo y fecha")
        @PatchMapping("/{id}/block")
        public Mono<ResponseEntity<UserResponseDto>> blockUser(
                        @Parameter(description = "ID del usuario") @PathVariable UUID id,
                        @jakarta.validation.Valid @RequestBody edu.pe.vallegrande.AuthenticationService.dto.BlockUserRequestDto request) {
                log.info("Solicitud para bloquear usuario con ID: {}", id);
                return userService.blockUser(id, request)
                                .map(user -> ResponseEntity.ok(user));
        }

        @Operation(summary = "Desbloquear usuario")
        @PatchMapping("/{id}/unblock")
        public Mono<ResponseEntity<UserResponseDto>> unblockUser(
                        @Parameter(description = "ID del usuario") @PathVariable UUID id) {
                log.info("Solicitud para desbloquear usuario con ID: {}", id);
                return userService.unblockUser(id)
                                .map(user -> ResponseEntity.ok(user));
        }

        @Operation(summary = "Obtener todos los usuarios bloqueados", description = "Lista solo los usuarios que están actualmente bloqueados")
        @GetMapping("/blocked")
        public Flux<UserResponseDto> getBlockedUsers(
                        @Parameter(description = "Número de página (opcional)") @RequestParam(required = false) Integer page,
                        @Parameter(description = "Tamaño de página (opcional)") @RequestParam(required = false) Integer size) {
                log.info("Solicitud para obtener usuarios bloqueados");

                Flux<UserResponseDto> blockedUsers = userService.getBlockedUsers();

                // Aplicar paginación si se especifica
                if (page != null && size != null) {
                        blockedUsers = blockedUsers.skip((long) page * size).take(size);
                }

                return blockedUsers;
        }

        @Operation(summary = "Verificar si existe un usuario por username")
        @GetMapping("/exists/{username}")
        public Mono<ResponseEntity<Boolean>> existsByUsername(
                        @Parameter(description = "Username del usuario") @PathVariable String username) {
                log.info("Verificando existencia de usuario con username: {}", username);
                return userService.existsByUsername(username)
                                .map(exists -> ResponseEntity.ok(exists));
        }

        @Operation(summary = "Debug - Validar datos de actualización")
        @PostMapping("/{id}/validate-update")
        public Mono<ResponseEntity<Map<String, Object>>> validateUpdateData(
                        @Parameter(description = "ID del usuario") @PathVariable UUID id,
                        @RequestBody UserUpdateRequestDto userUpdateRequestDto) {
                log.info("Validando datos de actualización para usuario ID: {}", id);

                Map<String, Object> validation = new HashMap<>();
                validation.put("id", id);
                validation.put("username", userUpdateRequestDto.getUsername());
                validation.put("usernameValid", userUpdateRequestDto.getUsername() != null
                                && !userUpdateRequestDto.getUsername().trim().isEmpty());
                validation.put("personId", userUpdateRequestDto.getPersonId());
                validation.put("personIdValid", userUpdateRequestDto.getPersonId() != null);
                validation.put("password", userUpdateRequestDto.getPassword() != null ? "***PROVIDED***" : null);
                validation.put("passwordValid", userUpdateRequestDto.getPassword() == null
                                || userUpdateRequestDto.getPassword().length() >= 8);
                validation.put("areaId", userUpdateRequestDto.getAreaId());
                validation.put("positionId", userUpdateRequestDto.getPositionId());
                validation.put("directManagerId", userUpdateRequestDto.getDirectManagerId());
                validation.put("status", userUpdateRequestDto.getStatus());
                validation.put("preferences", userUpdateRequestDto.getPreferences());

                return Mono.just(ResponseEntity.ok(validation));
        }

        @Operation(summary = "Forzar desbloqueo de usuarios expirados", 
                   description = "Desbloquea manualmente todos los usuarios cuyo blocked_until ya pasó")
        @PostMapping("/force-unblock-expired")
        public Mono<ResponseEntity<Map<String, Object>>> forceUnblockExpired() {
                log.info("🔧 Forzando desbloqueo de usuarios expirados");
                
                java.time.LocalDateTime now = DateTimeUtil.nowInPeru();
                
                return userService.getAllUsers(null, null, null, null)
                        .filter(user -> user.getBlockedUntil() != null)
                        .filter(user -> DateTimeUtil.isPast(user.getBlockedUntil()))
                        .flatMap(user -> {
                                log.info("Desbloqueando usuario expirado: {} (bloqueado hasta: {})", 
                                        user.getUsername(), user.getBlockedUntil());
                                return userService.unblockUser(user.getId());
                        })
                        .collectList()
                        .map(unlockedUsers -> {
                                Map<String, Object> response = new HashMap<>();
                                response.put("message", "Usuarios desbloqueados exitosamente");
                                response.put("count", unlockedUsers.size());
                                response.put("users", unlockedUsers.stream()
                                        .map(u -> u.getUsername())
                                        .toList());
                                response.put("timestamp", DateTimeUtil.formatForDisplay(now));
                                return ResponseEntity.ok(response);
                        });
        }
}