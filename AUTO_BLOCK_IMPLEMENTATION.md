# 🔒 Bloqueo Automático por Intentos Fallidos

## ✅ Implementación Completada

Se ha implementado el bloqueo automático de cuentas después de **3 intentos fallidos** de inicio de sesión por **24 horas**.

---

## 🎯 Características

### Bloqueo Automático
- ✅ **3 intentos fallidos** → Cuenta bloqueada
- ✅ **Duración:** 24 horas
- ✅ **Motivo automático:** "Cuenta bloqueada por 3 intentos fallidos de inicio de sesión"
- ✅ **Desbloqueo automático:** Después de 24 horas (scheduler cada 15 min)
- ✅ **Desbloqueo manual:** Endpoint `/api/v1/users/{id}/unblock`

### Reseteo de Intentos
- ✅ **Login exitoso:** Resetea contador a 0
- ✅ **Desbloqueo:** Resetea contador a 0

---

## 🔄 Flujo de Bloqueo

```
┌─────────────────────────┐
│  Usuario intenta login  │
│  con password incorrecta│
└───────────┬─────────────┘
            │
            ▼
┌─────────────────────────┐
│  login_attempts++       │
│  (1, 2, 3...)           │
└───────────┬─────────────┘
            │
            ▼
┌─────────────────────────┐
│  ¿login_attempts >= 3?  │
└───────────┬─────────────┘
            │ Sí
            ▼
┌─────────────────────────┐
│  BLOQUEAR CUENTA        │
│  blocked_until: +24h    │
│  block_reason: "3       │
│  intentos fallidos"     │
└───────────┬─────────────┘
            │
            ▼
┌─────────────────────────┐
│  Usuario no puede hacer │
│  login por 24 horas     │
└───────────┬─────────────┘
            │
            ▼
┌─────────────────────────┐
│  Scheduler desbloquea   │
│  automáticamente        │
│  (cada 15 minutos)      │
└─────────────────────────┘
```

---

## 📝 Código Implementado

### 1. AuthServiceImpl - Incrementar Intentos

```java
private Mono<Void> incrementLoginAttempts(User user) {
    return userRepository.incrementLoginAttempts(user.getId())
            .then(userRepository.findById(user.getId()))
            .flatMap(updatedUser -> {
                // Si supera 3 intentos, bloquear por 24 horas
                if (updatedUser.getLoginAttempts() != null && updatedUser.getLoginAttempts() >= 3) {
                    LocalDateTime blockedUntil = LocalDateTime.now().plusHours(24);
                    String blockReason = "Cuenta bloqueada por 3 intentos fallidos de inicio de sesión";
                    
                    log.warn("⚠️ Usuario {} bloqueado por {} intentos fallidos hasta: {}", 
                        updatedUser.getUsername(), updatedUser.getLoginAttempts(), blockedUntil);
                    
                    updatedUser.setBlockedUntil(blockedUntil);
                    updatedUser.setBlockReason(blockReason);
                    updatedUser.setBlockStart(LocalDateTime.now());
                    updatedUser.setUpdatedAt(LocalDateTime.now());
                    
                    return userRepository.save(updatedUser).then();
                }
                return Mono.empty();
            })
            .then();
}
```

### 2. UserRepository - Queries Actualizadas

```java
// Resetea intentos en login exitoso
@Query("UPDATE users SET last_login = :lastLogin, login_attempts = 0 WHERE id = :id")
Mono<Integer> updateLastLogin(UUID id, LocalDateTime lastLogin);

// Incrementa intentos en login fallido
@Query("UPDATE users SET login_attempts = login_attempts + 1 WHERE id = :id")
Mono<Integer> incrementLoginAttempts(UUID id);

// Bloquea usuario (NO cambia status)
@Query("UPDATE users SET blocked_until = :blockedUntil WHERE id = :id")
Mono<Integer> blockUser(UUID id, LocalDateTime blockedUntil);

// Desbloquea usuario y resetea intentos
@Query("UPDATE users SET blocked_until = NULL, block_reason = NULL, block_start = NULL, login_attempts = 0 WHERE id = :id")
Mono<Integer> unblockUser(UUID id);
```

---

## 🧪 Pruebas

### Escenario 1: Bloqueo por Intentos Fallidos

```bash
# Intento 1 - Fallido
curl -X POST http://localhost:5002/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username": "jperez", "password": "wrong1"}'
# Response: "Credenciales inválidas"
# login_attempts = 1

# Intento 2 - Fallido
curl -X POST http://localhost:5002/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username": "jperez", "password": "wrong2"}'
# Response: "Credenciales inválidas"
# login_attempts = 2

# Intento 3 - Fallido
curl -X POST http://localhost:5002/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username": "jperez", "password": "wrong3"}'
# Response: "Credenciales inválidas"
# login_attempts = 3
# ⚠️ CUENTA BLOQUEADA POR 24 HORAS

# Intento 4 - Bloqueado
curl -X POST http://localhost:5002/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username": "jperez", "password": "correct"}'
# Response: "Usuario bloqueado hasta: 2025-10-24T10:00:00. 
#            Motivo: Cuenta bloqueada por 3 intentos fallidos de inicio de sesión"
```

### Escenario 2: Login Exitoso Resetea Intentos

```bash
# Intento 1 - Fallido
curl -X POST http://localhost:5002/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username": "mgarcia", "password": "wrong"}'
# login_attempts = 1

# Intento 2 - Exitoso
curl -X POST http://localhost:5002/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username": "mgarcia", "password": "correct"}'
# Response: { "accessToken": "...", ... }
# login_attempts = 0 ✅ RESETEADO
```

### Escenario 3: Desbloqueo Manual

```bash
# Admin desbloquea manualmente
curl -X PATCH http://localhost:5002/api/v1/users/{userId}/unblock \
  -H "Authorization: Bearer {admin-token}"
# Response: Usuario desbloqueado
# login_attempts = 0
# blocked_until = NULL
```

---

## 📊 Logs del Sistema

### Login Fallido (Intento 1-2)
```
2025-10-23 10:00:00 INFO  Intento de login para usuario: jperez
2025-10-23 10:00:01 ERROR Error en login para usuario jperez: Credenciales inválidas
```

### Login Fallido (Intento 3 - Bloqueo)
```
2025-10-23 10:00:05 INFO  Intento de login para usuario: jperez
2025-10-23 10:00:06 WARN  ⚠️ Usuario jperez bloqueado por 3 intentos fallidos hasta: 2025-10-24T10:00:06
2025-10-23 10:00:06 ERROR Error en login para usuario jperez: Credenciales inválidas
```

### Intento de Login Bloqueado
```
2025-10-23 10:05:00 INFO  Intento de login para usuario: jperez
2025-10-23 10:05:01 ERROR Error en login para usuario jperez: Usuario bloqueado hasta: 2025-10-24T10:00:06. Motivo: Cuenta bloqueada por 3 intentos fallidos de inicio de sesión
```

### Desbloqueo Automático (Scheduler)
```
2025-10-24 10:15:00 INFO  Iniciando proceso de desbloqueo automático de usuarios
2025-10-24 10:15:01 INFO  Desbloqueando usuario: jperez (bloqueado hasta: 2025-10-24T10:00:06)
2025-10-24 10:15:02 INFO  Usuario desbloqueado: jperez
2025-10-24 10:15:02 INFO  Proceso de desbloqueo completado
```

---

## 🔐 Seguridad

### Protecciones Implementadas

1. ✅ **Límite de intentos:** 3 intentos fallidos
2. ✅ **Bloqueo temporal:** 24 horas
3. ✅ **Motivo registrado:** Auditoría completa
4. ✅ **Desbloqueo automático:** Sin intervención manual necesaria
5. ✅ **Reseteo en login exitoso:** Previene bloqueos innecesarios
6. ✅ **Status independiente:** El bloqueo no afecta el status del usuario

### Mejores Prácticas

- ✅ No revela si el username existe o no (siempre dice "Credenciales inválidas")
- ✅ Registra intentos fallidos para auditoría
- ✅ Bloqueo temporal (no permanente)
- ✅ Desbloqueo automático para evitar tickets de soporte

---

## ⚙️ Configuración

### Cambiar Número de Intentos

En `AuthServiceImpl.java` línea ~215:

```java
if (updatedUser.getLoginAttempts() != null && updatedUser.getLoginAttempts() >= 3) {
    // Cambiar 3 por el número deseado
}
```

### Cambiar Duración del Bloqueo

En `AuthServiceImpl.java` línea ~216:

```java
LocalDateTime blockedUntil = LocalDateTime.now().plusHours(24);
// Cambiar 24 por las horas deseadas
// O usar .plusMinutes(30) para minutos
```

### Cambiar Frecuencia de Desbloqueo

En `UserReactivationScheduler.java`:

```java
@Scheduled(cron = "0 */15 * * * *") // Cada 15 minutos
// Cambiar a "0 */5 * * * *" para cada 5 minutos
// O "0 0 * * * *" para cada hora
```

---

## 📈 Estadísticas

### Consultas SQL Útiles

```sql
-- Ver usuarios bloqueados actualmente
SELECT username, blocked_until, block_reason, login_attempts
FROM users
WHERE blocked_until > NOW();

-- Ver usuarios con intentos fallidos
SELECT username, login_attempts, last_login
FROM users
WHERE login_attempts > 0
ORDER BY login_attempts DESC;

-- Historial de bloqueos (últimas 24 horas)
SELECT username, block_start, blocked_until, block_reason
FROM users
WHERE block_start > NOW() - INTERVAL '24 hours'
ORDER BY block_start DESC;
```

---

## ✅ Checklist de Implementación

- [x] Método `incrementLoginAttempts` actualizado
- [x] Bloqueo automático después de 3 intentos
- [x] Duración de 24 horas
- [x] Motivo automático registrado
- [x] Reseteo de intentos en login exitoso
- [x] Desbloqueo automático (scheduler)
- [x] Desbloqueo manual disponible
- [x] Logs informativos
- [x] Queries optimizadas
- [x] Status independiente del bloqueo

---

**Implementado el:** 2025-10-23
**Versión:** 1.0.0
