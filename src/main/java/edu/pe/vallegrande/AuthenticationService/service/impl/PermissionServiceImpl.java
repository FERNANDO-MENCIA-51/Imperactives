package edu.pe.vallegrande.AuthenticationService.service.impl;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.stereotype.Service;

import edu.pe.vallegrande.AuthenticationService.exception.DuplicateResourceException;
import edu.pe.vallegrande.AuthenticationService.exception.ResourceNotFoundException;
import edu.pe.vallegrande.AuthenticationService.model.Permission;
import edu.pe.vallegrande.AuthenticationService.repository.PermissionRepository;
import edu.pe.vallegrande.AuthenticationService.service.PermissionService;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class PermissionServiceImpl implements PermissionService {

    private final PermissionRepository permissionRepository;

    @Override
    public Mono<Permission> createPermission(Permission permission) {
        permission.setCreatedAt(LocalDateTime.now());
        permission.setStatus(true);

        // Check if permission with same module, action, and resource already exists
        return permissionRepository.existsByModuleAndActionAndResource(
                permission.getModule(), permission.getAction(), permission.getResource())
                .flatMap(exists -> {
                    if (exists) {
                        return Mono
                                .error(new DuplicateResourceException("Permission already exists with these details"));
                    }
                    return permissionRepository.save(permission);
                });
    }

    @Override
    public Mono<Permission> getPermissionById(UUID id) {
        return permissionRepository.findById(id)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("Permission not found with id: " + id)));
    }

    @Override
    public Mono<Permission> getPermissionByDetails(String module, String action, String resource) {
        return permissionRepository.findByModuleAndActionAndResource(module, action, resource)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(
                        "Permission not found with module: " + module + ", action: " + action + ", resource: "
                                + resource)));
    }

    @Override
    public Flux<Permission> getAllPermissions(String module, Boolean status) {
        // Si no hay filtros, devolver todos
        if (module == null && status == null) {
            return permissionRepository.findAll();
        }

        // Si solo hay filtro de módulo
        if (module != null && status == null) {
            return permissionRepository.findByModule(module);
        }

        // Si solo hay filtro de status
        if (module == null && status != null) {
            return permissionRepository.findByStatus(status);
        }

        // Si hay ambos filtros
        return permissionRepository.findByModuleAndStatus(module, status);
    }

    @Override
    public Mono<Permission> updatePermission(UUID id, Permission permission) {
        return permissionRepository.findById(id)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("Permission not found with id: " + id)))
                .flatMap(existing -> {
                    existing.setModule(permission.getModule());
                    existing.setAction(permission.getAction());
                    existing.setResource(permission.getResource());
                    existing.setDisplayName(permission.getDisplayName());
                    existing.setDescription(permission.getDescription());
                    if (permission.getMunicipalCode() != null) {
                        existing.setMunicipalCode(permission.getMunicipalCode());
                    }
                    return permissionRepository.save(existing);
                });
    }

    @Override
    public Mono<Void> deletePermission(UUID id) {
        return permissionRepository.findById(id)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("Permission not found with id: " + id)))
                .flatMap(permission -> {
                    permission.setStatus(false);
                    return permissionRepository.save(permission);
                })
                .then();
    }

    @Override
    public Mono<Permission> restorePermission(UUID id) {
        return permissionRepository.findById(id)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("Permission not found with id: " + id)))
                .flatMap(permission -> {
                    permission.setStatus(true);
                    return permissionRepository.save(permission);
                });
    }
}
