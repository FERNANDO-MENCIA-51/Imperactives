package edu.pe.vallegrande.AuthenticationService.controller;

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

import edu.pe.vallegrande.AuthenticationService.dto.PermissionRequestDto;
import edu.pe.vallegrande.AuthenticationService.dto.PermissionResponseDto;
import edu.pe.vallegrande.AuthenticationService.model.Permission;
import edu.pe.vallegrande.AuthenticationService.service.PermissionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Controlador REST para la gestión de permisos del sistema
 * 
 * Este controlador maneja todas las operaciones CRUD para los permisos,
 * incluyendo la creación, consulta, actualización y eliminación.
 * Los permisos definen las acciones que pueden realizar los roles en el
 * sistema.
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/permissions")
@RequiredArgsConstructor
@Tag(name = "Permissions", description = "API para la gestión de permisos del sistema")
public class PermissionController {

        private final PermissionService permissionService;

        /**
         * Crear un nuevo permiso en el sistema
         * 
         * @param permissionRequestDto Datos del permiso a crear
         * @return Permiso creado con su ID generado
         */
        @Operation(summary = "Crear nuevo permiso", description = "Crea un nuevo permiso en el sistema con módulo, acción y recurso específicos")
        @ApiResponses(value = {
                        @ApiResponse(responseCode = "201", description = "Permiso creado exitosamente"),
                        @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos"),
                        @ApiResponse(responseCode = "409", description = "El permiso ya existe")
        })
        @PostMapping
        public Mono<ResponseEntity<PermissionResponseDto>> createPermission(
                        @Parameter(description = "Datos del permiso a crear", required = true) @Valid @RequestBody PermissionRequestDto permissionRequestDto) {

                log.info("Creando nuevo permiso: {}:{}:{}",
                                permissionRequestDto.getModule(),
                                permissionRequestDto.getAction(),
                                permissionRequestDto.getResource());

                return edu.pe.vallegrande.AuthenticationService.security.SecurityUtils.getCurrentUserId()
                                .flatMap(currentUserId -> edu.pe.vallegrande.AuthenticationService.security.SecurityUtils
                                                .getCurrentUserMunicipalCode()
                                                .map(municipalCode -> Permission.builder()
                                                                .module(permissionRequestDto.getModule())
                                                                .action(permissionRequestDto.getAction())
                                                                .resource(permissionRequestDto.getResource())
                                                                .displayName(permissionRequestDto.getDisplayName())
                                                                .description(permissionRequestDto.getDescription())
                                                                .createdBy(currentUserId) // ✅ Automático
                                                                .municipalCode(municipalCode) // ✅ Automático
                                                                .build()))
                                .flatMap(permissionService::createPermission)
                                .map(this::mapToResponseDto)
                                .map(responseDto -> {
                                        log.info("Permiso creado exitosamente con ID: {}", responseDto.getId());
                                        return ResponseEntity.status(HttpStatus.CREATED).body(responseDto);
                                })
                                .doOnError(error -> log.error("Error al crear permiso: {}", error.getMessage()));
        }

        /**
         * Obtener un permiso por su ID
         * 
         * @param id ID único del permiso
         * @return Datos completos del permiso
         */
        @Operation(summary = "Obtener permiso por ID", description = "Recupera la información completa de un permiso específico")
        @ApiResponses(value = {
                        @ApiResponse(responseCode = "200", description = "Permiso encontrado"),
                        @ApiResponse(responseCode = "404", description = "Permiso no encontrado")
        })
        @GetMapping("/{id}")
        public Mono<ResponseEntity<PermissionResponseDto>> getPermissionById(
                        @Parameter(description = "ID único del permiso", required = true) @PathVariable UUID id) {

                log.info("Consultando permiso con ID: {}", id);

                return permissionService.getPermissionById(id)
                                .map(this::mapToResponseDto)
                                .map(responseDto -> {
                                        log.info("Permiso encontrado: {}", responseDto.getId());
                                        return ResponseEntity.ok(responseDto);
                                })
                                .doOnError(error -> log.error("Error al consultar permiso {}: {}", id,
                                                error.getMessage()));
        }

        /**
         * Obtener todos los permisos del sistema con filtros opcionales
         * 
         * @param module Filtro opcional por módulo
         * @param status Filtro opcional por estado (true/false)
         * @return Lista de permisos filtrados
         */
        @Operation(summary = "Listar todos los permisos", description = "Obtiene la lista de permisos con filtros opcionales por módulo y estado")
        @ApiResponses(value = {
                        @ApiResponse(responseCode = "200", description = "Lista de permisos obtenida exitosamente")
        })
        @GetMapping
        public Flux<PermissionResponseDto> getAllPermissions(
                        @Parameter(description = "Filtrar por módulo") @RequestParam(required = false) String module,
                        @Parameter(description = "Filtrar por estado (true/false)") @RequestParam(required = false) Boolean status) {
                log.info("Consultando permisos con filtros - module: {}, status: {}", module, status);

                return permissionService.getAllPermissions(module, status)
                                .map(this::mapToResponseDto)
                                .doOnComplete(() -> log.info("Consulta de permisos completada"))
                                .doOnError(error -> log.error("Error al consultar permisos: {}", error.getMessage()));
        }

        /**
         * Actualizar un permiso existente
         * 
         * @param id                   ID del permiso a actualizar
         * @param permissionRequestDto Nuevos datos del permiso
         * @return Permiso actualizado
         */
        @Operation(summary = "Actualizar permiso", description = "Actualiza la información de un permiso existente")
        @ApiResponses(value = {
                        @ApiResponse(responseCode = "200", description = "Permiso actualizado exitosamente"),
                        @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos"),
                        @ApiResponse(responseCode = "404", description = "Permiso no encontrado")
        })
        @PutMapping("/{id}")
        public Mono<ResponseEntity<PermissionResponseDto>> updatePermission(
                        @Parameter(description = "ID del permiso a actualizar", required = true) @PathVariable UUID id,
                        @Parameter(description = "Nuevos datos del permiso", required = true) @Valid @RequestBody PermissionRequestDto permissionRequestDto) {

                log.info("Actualizando permiso con ID: {}", id);

                Permission permission = Permission.builder()
                                .module(permissionRequestDto.getModule())
                                .action(permissionRequestDto.getAction())
                                .resource(permissionRequestDto.getResource())
                                .displayName(permissionRequestDto.getDisplayName())
                                .description(permissionRequestDto.getDescription())
                                .build();

                return permissionService.updatePermission(id, permission)
                                .map(this::mapToResponseDto)
                                .map(responseDto -> {
                                        log.info("Permiso actualizado exitosamente: {}", id);
                                        return ResponseEntity.ok(responseDto);
                                })
                                .doOnError(error -> log.error("Error al actualizar permiso {}: {}", id,
                                                error.getMessage()));
        }

        /**
         * Eliminar permiso (borrado lógico)
         * 
         * @param id ID del permiso a eliminar
         * @return Confirmación de eliminación
         */
        @Operation(summary = "Eliminar permiso", description = "Elimina lógicamente un permiso del sistema (status=false)")
        @ApiResponses(value = {
                        @ApiResponse(responseCode = "204", description = "Permiso eliminado exitosamente"),
                        @ApiResponse(responseCode = "404", description = "Permiso no encontrado")
        })
        @DeleteMapping("/{id}")
        public Mono<ResponseEntity<Void>> deletePermission(
                        @Parameter(description = "ID del permiso a eliminar", required = true) @PathVariable UUID id) {

                log.info("Eliminando permiso con ID: {}", id);

                return permissionService.deletePermission(id)
                                .then(Mono.fromCallable(() -> {
                                        log.info("Permiso eliminado exitosamente: {}", id);
                                        return ResponseEntity.noContent().<Void>build();
                                }))
                                .doOnError(error -> log.error("Error al eliminar permiso {}: {}", id,
                                                error.getMessage()));
        }

        /**
         * Restaurar permiso eliminado
         * 
         * @param id ID del permiso a restaurar
         * @return Permiso restaurado
         */
        @Operation(summary = "Restaurar permiso", description = "Restaura un permiso previamente eliminado (status=true)")
        @ApiResponses(value = {
                        @ApiResponse(responseCode = "200", description = "Permiso restaurado exitosamente"),
                        @ApiResponse(responseCode = "404", description = "Permiso no encontrado")
        })
        @PatchMapping("/{id}/restore")
        public Mono<ResponseEntity<PermissionResponseDto>> restorePermission(
                        @Parameter(description = "ID del permiso a restaurar", required = true) @PathVariable UUID id) {

                log.info("Restaurando permiso con ID: {}", id);

                return permissionService.restorePermission(id)
                                .map(this::mapToResponseDto)
                                .map(responseDto -> {
                                        log.info("Permiso restaurado exitosamente: {}", id);
                                        return ResponseEntity.ok(responseDto);
                                })
                                .doOnError(error -> log.error("Error al restaurar permiso {}: {}", id,
                                                error.getMessage()));
        }

        /**
         * Buscar permiso por detalles específicos
         * 
         * @param module   Módulo del permiso
         * @param action   Acción del permiso
         * @param resource Recurso del permiso (opcional)
         * @return Permiso que coincide con los criterios
         */
        @Operation(summary = "Buscar permiso por detalles", description = "Busca un permiso específico por módulo, acción y recurso")
        @ApiResponses(value = {
                        @ApiResponse(responseCode = "200", description = "Permiso encontrado"),
                        @ApiResponse(responseCode = "404", description = "Permiso no encontrado")
        })
        @GetMapping("/search")
        public Mono<ResponseEntity<PermissionResponseDto>> getPermissionByDetails(
                        @Parameter(description = "Módulo del permiso", required = true) @RequestParam String module,
                        @Parameter(description = "Acción del permiso", required = true) @RequestParam String action,
                        @Parameter(description = "Recurso del permiso") @RequestParam(required = false) String resource) {

                log.info("Buscando permiso: {}:{}:{}", module, action, resource);

                return permissionService.getPermissionByDetails(module, action, resource)
                                .map(this::mapToResponseDto)
                                .map(responseDto -> {
                                        log.info("Permiso encontrado: {}", responseDto.getId());
                                        return ResponseEntity.ok(responseDto);
                                })
                                .doOnError(error -> log.error("Error al buscar permiso {}:{}:{}: {}",
                                                module, action, resource, error.getMessage()));
        }

        /**
         * Mapea una entidad Permission a su DTO de respuesta
         */
        private PermissionResponseDto mapToResponseDto(Permission permission) {
                return PermissionResponseDto.builder()
                                .id(permission.getId())
                                .module(permission.getModule())
                                .action(permission.getAction())
                                .resource(permission.getResource())
                                .displayName(permission.getDisplayName())
                                .description(permission.getDescription())
                                .createdAt(permission.getCreatedAt())
                                .createdBy(permission.getCreatedBy())
                                .status(permission.getStatus())
                                .municipalCode(permission.getMunicipalCode())
                                .build();
        }
}
