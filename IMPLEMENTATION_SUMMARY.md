# 📝 Resumen de Implementación - Sistema de Suspensión/Bloqueo

## ✅ Archivos Ya Creados/Actualizados

1. ✅ `schema.sql` - Campos agregados a tabla users
2. ✅ `migration_add_suspension_fields.sql` - Script de migración
3. ✅ `User.java` - Modelo actualizado con nuevos campos
4. ✅ `SuspendUserRequestDto.java` - DTO para suspender
5. ✅ `BlockUserRequestDto.java` - DTO para bloquear
6. ✅ `UserResponseDto.java` - Response actualizado
7. ✅ `UserService.java` - Interfaz actualizada

## 🔄 Archivos Pendientes de Actualizar

### 1. UserServiceImpl.java

Actualizar métodos `suspendUser` y `blockUser`:

```java
@Override
public Mono<UserResponseDto> suspendUser(UUID id, SuspendUserRequestDto request) {
    return SecurityUtils.getCurrentUserId()
            .defaultIfEmpty(UUID.fromString("00000000-0000-0000-0000-000000000000"))
            .flatMap(suspendedBy -> 
                userRepository.findById(id)
                    .switchIfEmpty(Mono.error(new ResourceNotFoundException("Usuario no encontrado")))
                    .flatMap(user -> {
                        user.setStatus("SUSPENDED");
                        user.setSuspensionReason(request.getReason());
                        user.setSuspensionStart(LocalDateTime.now());
                        user.setSuspensionEnd(request.getSuspensionEnd());
                        user.setSuspendedBy(suspendedBy);
                        user.setUpdatedAt(LocalDateTime.now());
                        
                        return userRepository.save(user);
                    })
            )
            .map(this::mapToResponseDto);
}

@Override
public Mono<UserResponseDto> blockUser(UUID id, BlockUserRequestDto request) {
    return userRepository.findById(id)
            .switchIfEmpty(Mono.error(new ResourceNotFoundException("Usuario no encontrado")))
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
            .map(this::mapToResponseDto);
}
```

Actualizar `mapToResponseDto`:

```java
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
```

### 2. UserController.java

Actualizar endpoints:

```java
@PatchMapping("/{id}/suspend")
public Mono<ResponseEntity<UserResponseDto>> suspendUser(
        @PathVariable UUID id,
        @Valid @RequestBody SuspendUserRequestDto request) {
    log.info("Solicitud para suspender usuario con ID: {}", id);
    return userService.suspendUser(id, request)
            .map(user -> ResponseEntity.ok(user));
}

@PatchMapping("/{id}/block")
public Mono<ResponseEntity<UserResponseDto>> blockUser(
        @PathVariable UUID id,
        @Valid @RequestBody BlockUserRequestDto request) {
    log.info("Solicitud para bloquear usuario con ID: {}", id);
    return userService.blockUser(id, request)
            .map(user -> ResponseEntity.ok(user));
}
```

### 3. Crear UserReactivationScheduler.java

```java
package edu.pe.vallegrande.AuthenticationService.scheduler;

import edu.pe.vallegrande.AuthenticationService.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
@Slf4j
public class UserReactivationScheduler {
    
    private final UserRepository userRepository;
    
    @Scheduled(cron = "0 0 * * * *") // Cada hora
    public void reactivateSuspendedUsers() {
        log.info("Iniciando proceso de reactivación automática de usuarios suspendidos");
        
        LocalDateTime now = LocalDateTime.now();
        
        userRepository.findAll()
            .filter(user -> "SUSPENDED".equals(user.getStatus()))
            .filter(user -> user.getSuspensionEnd() != null)
            .filter(user -> user.getSuspensionEnd().isBefore(now))
            .flatMap(user -> {
                log.info("Reactivando usuario suspendido: {}", user.getUsername());
                
                user.setStatus("ACTIVE");
                user.setSuspensionReason(null);
                user.setSuspensionStart(null);
                user.setSuspensionEnd(null);
                user.setSuspendedBy(null);
                user.setUpdatedAt(now);
                
                return userRepository.save(user);
            })
            .subscribe(
                user -> log.info("Usuario reactivado: {}", user.getUsername()),
                error -> log.error("Error al reactivar usuario: {}", error.getMessage())
            );
    }
    
    @Scheduled(cron = "0 */15 * * * *") // Cada 15 minutos
    public void unblockUsers() {
        log.info("Iniciando proceso de desbloqueo automático de usuarios");
        
        LocalDateTime now = LocalDateTime.now();
        
        userRepository.findAll()
            .filter(user -> user.getBlockedUntil() != null)
            .filter(user -> user.getBlockedUntil().isBefore(now))
            .flatMap(user -> {
                log.info("Desbloqueando usuario: {}", user.getUsername());
                
                user.setBlockedUntil(null);
                user.setBlockReason(null);
                user.setBlockStart(null);
                user.setUpdatedAt(now);
                
                return userRepository.save(user);
            })
            .subscribe(
                user -> log.info("Usuario desbloqueado: {}", user.getUsername()),
                error -> log.error("Error al desbloquear usuario: {}", error.getMessage())
            );
    }
}
```

### 4. Habilitar Scheduling

En `AuthenticationServiceApplication.java` agregar:

```java
@SpringBootApplication
@EnableScheduling  // ✅ Agregar
public class AuthenticationServiceApplication {
    // ...
}
```

### 5. Actualizar AuthServiceImpl.java

En el método `login`, agregar validaciones:

```java
// Verificar si está bloqueado
if (user.getBlockedUntil() != null && 
    user.getBlockedUntil().isAfter(LocalDateTime.now())) {
    return Mono.error(new RuntimeException(
        "Usuario bloqueado hasta: " + user.getBlockedUntil() +
        ". Motivo: " + user.getBlockReason()
    ));
}

// Verificar si está suspendido
if ("SUSPENDED".equals(user.getStatus())) {
    String message = "Usuario suspendido";
    if (user.getSuspensionEnd() != null) {
        message += " hasta: " + user.getSuspensionEnd();
    }
    if (user.getSuspensionReason() != null) {
        message += ". Motivo: " + user.getSuspensionReason();
    }
    return Mono.error(new RuntimeException(message));
}
```

## 📝 Pasos para Completar

1. Ejecutar script de migración en la BD
2. Actualizar UserServiceImpl con los nuevos métodos
3. Actualizar UserController con los nuevos endpoints
4. Crear UserReactivationScheduler
5. Agregar @EnableScheduling en Application
6. Actualizar validaciones en AuthServiceImpl
7. Compilar y probar

## 🧪 Pruebas

```bash
# Suspender usuario
curl -X PATCH http://localhost:5002/api/v1/users/{id}/suspend \
  -H "Authorization: Bearer {token}" \
  -H "Content-Type: application/json" \
  -d '{
    "reason": "Violación de políticas",
    "suspensionEnd": "2025-12-31T23:59:59"
  }'

# Bloquear usuario
curl -X PATCH http://localhost:5002/api/v1/users/{id}/block \
  -H "Authorization: Bearer {token}" \
  -H "Content-Type: application/json" \
  -d '{
    "reason": "Intentos fallidos",
    "durationHours": 24
  }'
```

## ✅ Checklist

- [x] Schema actualizado
- [x] Modelo User actualizado
- [x] DTOs creados
- [x] UserResponseDto actualizado
- [x] UserService interfaz actualizada
- [ ] UserServiceImpl actualizado
- [ ] UserController actualizado
- [ ] Scheduler creado
- [ ] @EnableScheduling agregado
- [ ] AuthService validaciones agregadas
- [ ] Migración ejecutada en BD
- [ ] Pruebas realizadas
