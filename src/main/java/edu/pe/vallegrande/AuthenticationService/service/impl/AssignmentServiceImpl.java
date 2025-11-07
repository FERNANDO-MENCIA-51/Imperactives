package edu.pe.vallegrande.AuthenticationService.service.impl;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.stereotype.Service;

import edu.pe.vallegrande.AuthenticationService.dto.AssignRoleRequestDto;
import edu.pe.vallegrande.AuthenticationService.dto.RolePermissionAssignmentDto;
import edu.pe.vallegrande.AuthenticationService.dto.UserRoleAssignmentDto;
import edu.pe.vallegrande.AuthenticationService.exception.DuplicateResourceException;
import edu.pe.vallegrande.AuthenticationService.exception.ResourceNotFoundException;
import edu.pe.vallegrande.AuthenticationService.model.Permission;
import edu.pe.vallegrande.AuthenticationService.model.RolePermission;
import edu.pe.vallegrande.AuthenticationService.model.UserRole;
import edu.pe.vallegrande.AuthenticationService.repository.PermissionRepository;
import edu.pe.vallegrande.AuthenticationService.repository.RolePermissionRepository;
import edu.pe.vallegrande.AuthenticationService.repository.RoleRepository;
import edu.pe.vallegrande.AuthenticationService.repository.UserRepository;
import edu.pe.vallegrande.AuthenticationService.repository.UserRoleRepository;
import edu.pe.vallegrande.AuthenticationService.service.AssignmentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Implementación del servicio de asignaciones
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AssignmentServiceImpl implements AssignmentService {

    private final UserRoleRepository userRoleRepository;
    private final RolePermissionRepository rolePermissionRepository;
    private final PermissionRepository permissionRepository;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;

    // === GESTIÓN USUARIO-ROL ===

    @Override
    public Flux<UserRoleAssignmentDto> getUserRoles(UUID userId) {
        log.info("Obteniendo roles del usuario: {}", userId);

        return userRepository.findById(userId)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("Usuario no encontrado con ID: " + userId)))
                .flatMapMany(user -> userRoleRepository.findByUserId(userId)
                        .flatMap(this::mapUserRoleToDto));
    }

    @Override
    public Mono<UserRoleAssignmentDto> assignRoleToUser(UUID userId, UUID roleId, AssignRoleRequestDto request) {
        log.info("Asignando rol {} al usuario {}", roleId, userId);

        return userRepository.findById(userId)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("Usuario no encontrado con ID: " + userId)))
                .then(roleRepository.findById(roleId))
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("Rol no encontrado con ID: " + roleId)))
                .then(userRoleRepository.existsByUserIdAndRoleId(userId, roleId))
                .flatMap(exists -> {
                    if (exists) {
                        return Mono.error(new DuplicateResourceException("El usuario ya tiene asignado este rol"));
                    }
                    return Mono.just(exists);
                })
                .then(Mono.zip(
                        edu.pe.vallegrande.AuthenticationService.security.SecurityUtils.getCurrentUserId()
                                .defaultIfEmpty(UUID.fromString("00000000-0000-0000-0000-000000000000")),
                        edu.pe.vallegrande.AuthenticationService.security.SecurityUtils.getCurrentUserMunicipalCode()
                                .defaultIfEmpty(UUID.fromString("00000000-0000-0000-0000-000000000000"))))
                .map(tuple -> {
                    UUID assignedBy = tuple.getT1();
                    UUID municipalCode = tuple.getT2();

                    UserRole userRole = UserRole.builder()
                            .userId(userId)
                            .roleId(roleId)
                            .assignedBy(assignedBy) // ✅ Automático del usuario logueado
                            .assignedAt(LocalDateTime.now())
                            .expirationDate(request.getExpirationDate())
                            .active(request.getActive() != null ? request.getActive() : true)
                            .municipalCode(municipalCode) // ✅ Automático del usuario logueado
                            .build();

                    return userRole;
                })
                .flatMap(userRoleRepository::save)
                .flatMap(this::mapUserRoleToDto)
                .doOnSuccess(assignment -> log.info("Rol asignado exitosamente: {} -> {}", userId, roleId));
    }

    @Override
    public Mono<Void> removeRoleFromUser(UUID userId, UUID roleId) {
        log.info("Quitando rol {} del usuario {}", roleId, userId);

        return userRoleRepository.existsByUserIdAndRoleId(userId, roleId)
                .flatMap(exists -> {
                    if (!exists) {
                        return Mono.error(new ResourceNotFoundException("Asignación no encontrada"));
                    }
                    return userRoleRepository.deleteByUserIdAndRoleId(userId, roleId);
                })
                .doOnSuccess(unused -> log.info("Rol removido exitosamente: {} -> {}", userId, roleId));
    }

    // === GESTIÓN ROL-PERMISO ===

    @Override
    public Flux<RolePermissionAssignmentDto> getRolePermissions(UUID roleId) {
        log.info("Obteniendo permisos del rol: {}", roleId);

        return roleRepository.findById(roleId)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("Rol no encontrado con ID: " + roleId)))
                .flatMapMany(role -> rolePermissionRepository.findByRoleId(roleId)
                        .map(this::mapRolePermissionToDto));
    }

    @Override
    public Mono<RolePermissionAssignmentDto> assignPermissionToRole(UUID roleId, UUID permissionId) {
        log.info("Asignando permiso {} al rol {}", permissionId, roleId);

        return roleRepository.findById(roleId)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("Rol no encontrado con ID: " + roleId)))
                .then(rolePermissionRepository.existsByRoleIdAndPermissionId(roleId, permissionId))
                .flatMap(exists -> {
                    if (exists) {
                        return Mono.error(new DuplicateResourceException("El rol ya tiene asignado este permiso"));
                    }
                    return Mono.just(exists);
                })
                .then(edu.pe.vallegrande.AuthenticationService.security.SecurityUtils.getCurrentUserMunicipalCode()
                        .defaultIfEmpty(UUID.fromString("00000000-0000-0000-0000-000000000000")))
                .map(municipalCode -> {
                    RolePermission rolePermission = RolePermission.builder()
                            .roleId(roleId)
                            .permissionId(permissionId)
                            .createdAt(LocalDateTime.now())
                            .status(true)
                            .municipalCode(municipalCode) // ✅ Automático del usuario logueado
                            .build();

                    return rolePermission;
                })
                .flatMap(rolePermissionRepository::save)
                .map(this::mapRolePermissionToDto)
                .doOnSuccess(assignment -> log.info("Permiso asignado exitosamente: {} -> {}", roleId, permissionId));
    }

    @Override
    public Mono<Void> removePermissionFromRole(UUID roleId, UUID permissionId) {
        log.info("Quitando permiso {} del rol {}", permissionId, roleId);

        return rolePermissionRepository.findByRoleIdAndPermissionId(roleId, permissionId)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("Asignación no encontrada")))
                .flatMap(rolePermission -> {
                    rolePermission.setStatus(false);
                    return rolePermissionRepository.save(rolePermission);
                })
                .then()
                .doOnSuccess(unused -> log.info("Permiso removido exitosamente: {} -> {}", roleId, permissionId));
    }

    @Override
    public Mono<RolePermissionAssignmentDto> restorePermissionToRole(UUID roleId, UUID permissionId) {
        log.info("Restaurando permiso {} al rol {}", permissionId, roleId);

        return rolePermissionRepository.findByRoleIdAndPermissionId(roleId, permissionId)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("Asignación no encontrada")))
                .flatMap(rolePermission -> {
                    rolePermission.setStatus(true);
                    return rolePermissionRepository.save(rolePermission);
                })
                .map(this::mapRolePermissionToDto)
                .doOnSuccess(assignment -> log.info("Permiso restaurado exitosamente: {} -> {}", roleId, permissionId));
    }

    // === CONSULTAS AVANZADAS ===

    @Override
    public Flux<RolePermissionAssignmentDto> getUserEffectivePermissions(UUID userId) {
        log.info("Obteniendo permisos efectivos del usuario: {}", userId);

        return permissionRepository.findUserPermissions(userId)
                .map(this::mapPermissionToDto);
    }

    // === MÉTODOS AUXILIARES ===

    private Mono<UserRoleAssignmentDto> mapUserRoleToDto(UserRole userRole) {
        return Mono.zip(
                userRepository.findById(userRole.getUserId()),
                roleRepository.findById(userRole.getRoleId()),
                userRole.getAssignedBy() != null ? userRepository.findById(userRole.getAssignedBy()) : Mono.empty())
                .map(tuple -> {
                    var user = tuple.getT1();
                    var role = tuple.getT2();
                    var assignedByUser = tuple.getT3();

                    return UserRoleAssignmentDto.builder()
                            .userId(userRole.getUserId())
                            .username(user.getUsername())
                            .roleId(userRole.getRoleId())
                            .roleName(role.getName())
                            .roleDescription(role.getDescription())
                            .assignedBy(userRole.getAssignedBy())
                            .assignedByUsername(assignedByUser != null ? assignedByUser.getUsername() : null)
                            .assignedAt(userRole.getAssignedAt())
                            .expirationDate(userRole.getExpirationDate())
                            .active(userRole.getActive())
                            .municipalCode(userRole.getMunicipalCode()) // ✅ Incluir código de municipalidad
                            .build();
                });
    }

    private RolePermissionAssignmentDto mapRolePermissionToDto(RolePermission rolePermission) {
        // Implementación temporal - en producción obtener datos completos de BD
        return RolePermissionAssignmentDto.builder()
                .roleId(rolePermission.getRoleId())
                .roleName("Role Name") // Temporal
                .permissionId(rolePermission.getPermissionId())
                .module("Module") // Temporal
                .action("Action") // Temporal
                .resource("Resource") // Temporal
                .description("Description") // Temporal
                .createdAt(rolePermission.getCreatedAt())
                .status(rolePermission.getStatus())
                .municipalCode(rolePermission.getMunicipalCode()) // ✅ Incluir código de municipalidad
                .build();
    }

    private RolePermissionAssignmentDto mapPermissionToDto(Permission permission) {
        return RolePermissionAssignmentDto.builder()
                .permissionId(permission.getId())
                .module(permission.getModule())
                .action(permission.getAction())
                .resource(permission.getResource())
                .description(permission.getDescription())
                .createdAt(permission.getCreatedAt())
                .build();
    }
}