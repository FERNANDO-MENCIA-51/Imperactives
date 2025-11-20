package edu.pe.vallegrande.AuthenticationService.service;

import java.util.UUID;

import edu.pe.vallegrande.AuthenticationService.dto.UserCreateRequestDto;
import edu.pe.vallegrande.AuthenticationService.dto.UserResponseDto;
import edu.pe.vallegrande.AuthenticationService.dto.UserUpdateRequestDto;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Interfaz del servicio para la gestión de usuarios
 */
public interface UserService {

    /**
     * Crear un nuevo usuario
     */
    Mono<UserResponseDto> createUser(UserCreateRequestDto userCreateRequestDto);

    /**
     * Obtener todos los usuarios con filtros opcionales
     */
    Flux<UserResponseDto> getAllUsers(String status, UUID areaId, UUID positionId, UUID managerId);

    /**
     * Obtener usuario por ID
     */
    Mono<UserResponseDto> getUserById(UUID id);

    /**
     * Obtener usuario por username
     */
    Mono<UserResponseDto> getUserByUsername(String username);

    /**
     * Actualizar un usuario
     */
    Mono<UserResponseDto> updateUser(UUID id, UserUpdateRequestDto userUpdateRequestDto);

    /**
     * Eliminar un usuario (cambio de status a INACTIVE)
     */
    Mono<Void> deleteUser(UUID id, UUID updatedBy);

    /**
     * Restaurar un usuario eliminado
     */
    Mono<UserResponseDto> restoreUser(UUID id, UUID updatedBy);

    /**
     * Suspender usuario con motivo y fecha
     */
    Mono<UserResponseDto> suspendUser(UUID id, edu.pe.vallegrande.AuthenticationService.dto.SuspendUserRequestDto request);

    /**
     * Bloquear usuario temporalmente con motivo y fecha
     */
    Mono<UserResponseDto> blockUser(UUID id, edu.pe.vallegrande.AuthenticationService.dto.BlockUserRequestDto request);

    /**
     * Desbloquear usuario
     */
    Mono<UserResponseDto> unblockUser(UUID id);

    /**
     * Obtener todos los usuarios bloqueados actualmente
     */
    Flux<UserResponseDto> getBlockedUsers();

    /**
     * Verificar si existe un usuario por username
     */
    Mono<Boolean> existsByUsername(String username);

    /**
     * Actualizar último login
     */
    Mono<Void> updateLastLogin(UUID id);

    /**
     * Incrementar intentos de login fallidos
     */
    Mono<Void> incrementLoginAttempts(UUID id);
}