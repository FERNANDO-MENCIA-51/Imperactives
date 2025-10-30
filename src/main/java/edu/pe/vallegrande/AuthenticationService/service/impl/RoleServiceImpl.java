package edu.pe.vallegrande.AuthenticationService.service.impl;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.stereotype.Service;

import edu.pe.vallegrande.AuthenticationService.dto.RoleRequestDto;
import edu.pe.vallegrande.AuthenticationService.dto.RoleResponseDto;
import edu.pe.vallegrande.AuthenticationService.exception.DuplicateResourceException;
import edu.pe.vallegrande.AuthenticationService.exception.ResourceNotFoundException;
import edu.pe.vallegrande.AuthenticationService.model.Role;
import edu.pe.vallegrande.AuthenticationService.repository.RoleRepository;
import edu.pe.vallegrande.AuthenticationService.service.RoleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Implementación del servicio para la gestión de roles
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RoleServiceImpl implements RoleService {

    private final RoleRepository roleRepository;

    @Override
    public Mono<RoleResponseDto> createRole(RoleRequestDto roleRequestDto) {
        log.info("Creando nuevo rol: {}", roleRequestDto.getName());

        return roleRepository.existsByName(roleRequestDto.getName())
                .flatMap(exists -> {
                    if (exists) {
                        return Mono.error(new DuplicateResourceException(
                                "Ya existe un rol con el nombre: " + roleRequestDto.getName()));
                    }
                    return Mono.just(exists);
                })
                .then(edu.pe.vallegrande.AuthenticationService.security.SecurityUtils.getCurrentUserId())
                .flatMap(currentUserId -> edu.pe.vallegrande.AuthenticationService.security.SecurityUtils
                        .getCurrentUserMunicipalCode()
                        .map(municipalCode -> {
                            Role role = Role.builder()
                                    .name(roleRequestDto.getName())
                                    .description(roleRequestDto.getDescription())
                                    .isSystem(
                                            roleRequestDto.getIsSystem() != null ? roleRequestDto.getIsSystem() : false)
                                    .active(roleRequestDto.getActive() != null ? roleRequestDto.getActive() : true)
                                    .createdAt(LocalDateTime.now())
                                    .createdBy(currentUserId) // ✅ Automático
                                    .municipalCode(municipalCode) // ✅ Automático
                                    .build();

                            return role;
                        }))
                .flatMap(roleRepository::save)
                .map(this::mapToResponseDto)
                .doOnSuccess(role -> log.info("Rol creado exitosamente: {}", role.getName()))
                .doOnError(error -> log.error("Error al crear rol: {}", error.getMessage()));
    }

    @Override
    public Flux<RoleResponseDto> getAllRoles(Boolean active) {
        log.info("Obteniendo roles con filtro active: {}", active);

        if (active == null) {
            return roleRepository.findAll()
                    .map(this::mapToResponseDto)
                    .doOnComplete(() -> log.info("Todos los roles obtenidos exitosamente"));
        } else if (active) {
            return roleRepository.findByActiveTrue()
                    .map(this::mapToResponseDto)
                    .doOnComplete(() -> log.info("Roles activos obtenidos exitosamente"));
        } else {
            return roleRepository.findByActiveFalse()
                    .map(this::mapToResponseDto)
                    .doOnComplete(() -> log.info("Roles inactivos obtenidos exitosamente"));
        }
    }

    @Override
    public Mono<RoleResponseDto> getRoleById(UUID id) {
        log.info("Obteniendo rol por ID: {}", id);
        return roleRepository.findById(id)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("Rol no encontrado con ID: " + id)))
                .map(this::mapToResponseDto)
                .doOnSuccess(role -> log.info("Rol encontrado: {}", role.getName()));
    }

    @Override
    public Mono<RoleResponseDto> getRoleByName(String name) {
        log.info("Obteniendo rol por nombre: {}", name);
        return roleRepository.findByName(name)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("Rol no encontrado con nombre: " + name)))
                .map(this::mapToResponseDto)
                .doOnSuccess(role -> log.info("Rol encontrado: {}", role.getName()));
    }

    @Override
    public Mono<RoleResponseDto> updateRole(UUID id, RoleRequestDto roleRequestDto) {
        log.info("Actualizando rol con ID: {}", id);

        return roleRepository.findById(id)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("Rol no encontrado con ID: " + id)))
                .flatMap(existingRole -> {
                    // Verificar si el nombre ya existe en otro rol
                    if (!existingRole.getName().equals(roleRequestDto.getName())) {
                        return roleRepository.existsByNameAndIdNot(roleRequestDto.getName(), id)
                                .flatMap(exists -> {
                                    if (exists) {
                                        return Mono.error(new DuplicateResourceException(
                                                "Ya existe un rol con el nombre: " + roleRequestDto.getName()));
                                    }
                                    return Mono.just(existingRole);
                                });
                    }
                    return Mono.just(existingRole);
                })
                .flatMap(existingRole -> {
                    Role updatedRole = Role.builder()
                            .id(existingRole.getId())
                            .name(roleRequestDto.getName())
                            .description(roleRequestDto.getDescription())
                            .isSystem(roleRequestDto.getIsSystem() != null ? roleRequestDto.getIsSystem()
                                    : existingRole.getIsSystem())
                            .active(roleRequestDto.getActive() != null ? roleRequestDto.getActive()
                                    : existingRole.getActive())
                            .createdAt(existingRole.getCreatedAt())
                            .createdBy(existingRole.getCreatedBy())
                            .municipalCode(existingRole.getMunicipalCode()) // ✅ Mantener el original
                            .build();

                    return roleRepository.save(updatedRole);
                })
                .map(this::mapToResponseDto)
                .doOnSuccess(role -> log.info("Rol actualizado exitosamente: {}", role.getName()))
                .doOnError(error -> log.error("Error al actualizar rol: {}", error.getMessage()));
    }

    @Override
    public Mono<Void> deleteRole(UUID id) {
        log.info("Eliminando rol con ID: {}", id);

        return roleRepository.findById(id)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("Rol no encontrado con ID: " + id)))
                .flatMap(role -> {
                    if (role.getIsSystem()) {
                        return Mono.error(new IllegalStateException("No se puede eliminar un rol del sistema"));
                    }
                    return roleRepository.updateActiveStatus(id, false);
                })
                .then()
                .doOnSuccess(unused -> log.info("Rol eliminado exitosamente con ID: {}", id))
                .doOnError(error -> log.error("Error al eliminar rol: {}", error.getMessage()));
    }

    @Override
    public Mono<RoleResponseDto> restoreRole(UUID id) {
        log.info("Restaurando rol con ID: {}", id);

        return roleRepository.findById(id)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("Rol no encontrado con ID: " + id)))
                .flatMap(role -> {
                    if (role.getActive()) {
                        return Mono.error(new IllegalStateException("El rol ya está activo"));
                    }
                    return roleRepository.updateActiveStatus(id, true)
                            .then(Mono.just(role));
                })
                .map(this::mapToResponseDto)
                .doOnSuccess(role -> log.info("Rol restaurado exitosamente: {}", role.getName()))
                .doOnError(error -> log.error("Error al restaurar rol: {}", error.getMessage()));
    }

    /**
     * Mapea una entidad Role a RoleResponseDto
     */
    private RoleResponseDto mapToResponseDto(Role role) {
        return RoleResponseDto.builder()
                .id(role.getId())
                .name(role.getName())
                .description(role.getDescription())
                .isSystem(role.getIsSystem())
                .active(role.getActive())
                .createdAt(role.getCreatedAt())
                .createdBy(role.getCreatedBy())
                .municipalCode(role.getMunicipalCode())
                .build();
    }
}