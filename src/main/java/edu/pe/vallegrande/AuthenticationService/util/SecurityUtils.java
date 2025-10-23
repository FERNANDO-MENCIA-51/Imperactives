package edu.pe.vallegrande.AuthenticationService.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.security.core.context.SecurityContext;
import reactor.core.publisher.Mono;

import java.util.Map;
import java.util.UUID;

/**
 * Utilidades para obtener información del usuario autenticado
 */
@Slf4j
public class SecurityUtils {

    /**
     * Obtiene el ID del usuario autenticado desde el contexto de seguridad
     */
    public static Mono<UUID> getCurrentUserId() {
        return ReactiveSecurityContextHolder.getContext()
                .map(SecurityContext::getAuthentication)
                .filter(Authentication::isAuthenticated)
                .flatMap(auth -> {
                    Object principal = auth.getPrincipal();
                    if (principal instanceof Map) {
                        @SuppressWarnings("unchecked")
                        Map<String, Object> claims = (Map<String, Object>) principal;
                        Object userIdObj = claims.get("userId");
                        if (userIdObj != null) {
                            try {
                                return Mono.just(UUID.fromString(userIdObj.toString()));
                            } catch (IllegalArgumentException e) {
                                log.error("Error al parsear userId: {}", userIdObj, e);
                                return Mono.empty();
                            }
                        }
                    }
                    log.warn("No se pudo extraer userId del contexto de seguridad");
                    return Mono.empty();
                })
                .switchIfEmpty(Mono.empty());
    }

    /**
     * Obtiene el código municipal del usuario autenticado desde el contexto de seguridad
     */
    public static Mono<UUID> getCurrentUserMunicipalCode() {
        return ReactiveSecurityContextHolder.getContext()
                .map(SecurityContext::getAuthentication)
                .filter(Authentication::isAuthenticated)
                .flatMap(auth -> {
                    Object principal = auth.getPrincipal();
                    if (principal instanceof Map) {
                        @SuppressWarnings("unchecked")
                        Map<String, Object> claims = (Map<String, Object>) principal;
                        Object municipalCodeObj = claims.get("municipalCode");
                        if (municipalCodeObj != null) {
                            try {
                                return Mono.just(UUID.fromString(municipalCodeObj.toString()));
                            } catch (IllegalArgumentException e) {
                                log.error("Error al parsear municipalCode: {}", municipalCodeObj, e);
                                return Mono.empty();
                            }
                        }
                    }
                    log.warn("No se pudo extraer municipalCode del contexto de seguridad");
                    return Mono.empty();
                })
                .switchIfEmpty(Mono.empty());
    }

    /**
     * Obtiene el username del usuario autenticado
     */
    public static Mono<String> getCurrentUsername() {
        return ReactiveSecurityContextHolder.getContext()
                .map(SecurityContext::getAuthentication)
                .filter(Authentication::isAuthenticated)
                .map(Authentication::getName)
                .switchIfEmpty(Mono.empty());
    }
}
