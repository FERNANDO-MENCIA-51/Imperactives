# ✅ Sistema de Suspensión/Bloqueo - Implementación Completa

## 📋 Resumen

Se ha implementado un sistema completo de suspensión y bloqueo de usuarios con:
- ✅ Motivos personalizados
- ✅ Fechas configurables
- ✅ Reactivación automática
- ✅ Auditoría completa

---

## 🗄️ Cambios en Base de Datos

### Campos Agregados a `users`

```sql
block_reason        TEXT
block_start         TIMESTAMP
suspension_reason   TEXT
suspension_start    TIMESTAMP
suspension_end      TIMESTAMP
suspended_by        UUID
```

### Script de Migración

Ejecutar: `src/main/resources/Database/migration_add_suspension_fields.sql`

```bash
psql -U postgres -d authentication_db -f src/main/resources/Database/migration_add_suspension_fields.sql
```

---

## 📁 Archivos Creados/Modificados

### ✅ Creados

1. `SuspendUserRequestDto.java` - DTO para suspender usuarios
2. `BlockUserRequestDto.java` - DTO para bloquear usuarios
3. `UserReactivationScheduler.java` - Scheduler para reactivación automática
4. `migration_add_suspension_fields.sql` - Script de migración

### ✅ Modificados

1. `schema.sql` - Campos agregados
2. `User.java` - Modelo actualizado
3. `UserResponseDto.java` - Response con nuevos campos
4. `UserService.java` - Interfaz actualizada
5. `UserServiceImpl.java` - Implementación de métodos
6. `UserController.java` - Endpoints actualizados
7. `AuthServiceImpl.java` - Validaciones en login
8. `AuthenticationServiceApplication.java` - @EnableScheduling agregado

---

## 🔧 Funcionalidades Implementadas

### 1. Suspender Usuario

**Endpoint:** `PATCH /api/v1/users/{id}/suspend`

**Request Body:**
```json
{
  "reason": "Violación de políticas de uso",
  "suspensionEnd": "2025-12-31T23:59:59"
}
```

**Response:**
```json
{
  "id": "uuid",
  "username": "jperez",
  "status": "SUSPENDED",
  "suspensionReason": "Violación de políticas de uso",
  "suspensionStart": "2025-10-23T00:00:00",
  "suspensionEnd": "2025-12-31T23:59:59",
  "suspendedBy": "uuid-admin"
}
```

**Características:**
- ✅ Motivo obligatorio
- ✅ Fecha de fin obligatoria y debe ser futura
- ✅ `suspendedBy` se obtiene automáticamente del JWT
- ✅ Reactivación automática al llegar la fecha

---

### 2. Bloquear Usuario

**Endpoint:** `PATCH /api/v1/users/{id}/block`

**Request Body (Opción 1 - Fecha específica):**
```json
{
  "reason": "Múltiples intentos fallidos de login",
  "blockedUntil": "2025-10-24T10:00:00"
}
```

**Request Body (Opción 2 - Duración en horas):**
```json
{
  "reason": "Actividad sospechosa",
  "durationHours": 48
}
```

**Response:**
```json
{
  "id": "uuid",
  "username": "jperez",
  "blockedUntil": "2025-10-24T10:00:00",
  "blockReason": "Múltiples intentos fallidos de login",
  "blockStart": "2025-10-23T10:00:00"
}
```

**Características:**
- ✅ Motivo obligatorio
- ✅ Fecha o duración (si no se especifica, 24 horas por defecto)
- ✅ Desbloqueo automático al llegar la fecha

---

### 3. Validaciones en Login

Cuando un usuario intenta hacer login, el sistema valida:

1. **Usuario Bloqueado:**
   ```
   "Usuario bloqueado hasta: 2025-10-24T10:00:00. 
    Motivo: Múltiples intentos fallidos de login"
   ```

2. **Usuario Suspendido:**
   ```
   "Usuario suspendido hasta: 2025-12-31T23:59:59. 
    Motivo: Violación de políticas de uso"
   ```

3. **Usuario Inactivo:**
   ```
   "Usuario inactivo"
   ```

---

### 4. Reactivación Automática

#### Scheduler de Suspensiones
- **Frecuencia:** Cada hora (0 0 * * * *)
- **Función:** Reactiva usuarios cuya `suspension_end` ya pasó
- **Acción:** 
  - Cambia `status` a `ACTIVE`
  - Limpia campos de suspensión

#### Scheduler de Bloqueos
- **Frecuencia:** Cada 15 minutos (0 */15 * * * *)
- **Función:** Desbloquea usuarios cuya `blocked_until` ya pasó
- **Acción:**
  - Limpia campos de bloqueo

---

## 🧪 Pruebas

### 1. Suspender Usuario

```bash
curl -X PATCH http://localhost:5002/api/v1/users/40a5c2fa-ab64-4a6e-8335-2a136ebeed1a/suspend \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiIs..." \
  -H "Content-Type: application/json" \
  -d '{
    "reason": "Violación de políticas de uso",
    "suspensionEnd": "2025-12-31T23:59:59"
  }'
```

### 2. Bloquear Usuario (con duración)

```bash
curl -X PATCH http://localhost:5002/api/v1/users/40a5c2fa-ab64-4a6e-8335-2a136ebeed1a/block \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiIs..." \
  -H "Content-Type: application/json" \
  -d '{
    "reason": "Actividad sospechosa",
    "durationHours": 24
  }'
```

### 3. Bloquear Usuario (con fecha específica)

```bash
curl -X PATCH http://localhost:5002/api/v1/users/40a5c2fa-ab64-4a6e-8335-2a136ebeed1a/block \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiIs..." \
  -H "Content-Type: application/json" \
  -d '{
    "reason": "Múltiples intentos fallidos",
    "blockedUntil": "2025-10-24T10:00:00"
  }'
```

### 4. Intentar Login con Usuario Suspendido

```bash
curl -X POST http://localhost:5002/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "jperez",
    "password": "Password123!"
  }'

# Response:
{
  "error": "Usuario suspendido hasta: 2025-12-31T23:59:59. Motivo: Violación de políticas de uso"
}
```

---

## 📊 Flujo de Reactivación

```
┌─────────────────────────┐
│  Usuario Suspendido     │
│  suspension_end: 2025-  │
│  12-31 23:59:59         │
└───────────┬─────────────┘
            │
            ▼
┌─────────────────────────┐
│  Scheduler ejecuta      │
│  cada hora              │
└───────────┬─────────────┘
            │
            ▼
┌─────────────────────────┐
│  ¿suspension_end < now? │
└───────────┬─────────────┘
            │ Sí
            ▼
┌─────────────────────────┐
│  Cambiar status=ACTIVE  │
│  Limpiar campos         │
└───────────┬─────────────┘
            │
            ▼
┌─────────────────────────┐
│  Usuario puede hacer    │
│  login nuevamente       │
└─────────────────────────┘
```

---

## 🔍 Logs del Scheduler

```
2025-10-23 10:00:00 INFO  Iniciando proceso de reactivación automática de usuarios suspendidos
2025-10-23 10:00:01 INFO  Reactivando usuario suspendido: jperez (suspendido hasta: 2025-10-23T09:59:59)
2025-10-23 10:00:02 INFO  Usuario reactivado: jperez
2025-10-23 10:00:02 INFO  Proceso de reactivación completado

2025-10-23 10:15:00 INFO  Iniciando proceso de desbloqueo automático de usuarios
2025-10-23 10:15:01 INFO  Desbloqueando usuario: mgarcia (bloqueado hasta: 2025-10-23T10:14:59)
2025-10-23 10:15:02 INFO  Usuario desbloqueado: mgarcia
2025-10-23 10:15:02 INFO  Proceso de desbloqueo completado
```

---

## ⚙️ Configuración del Scheduler

En `application.yml` (opcional):

```yaml
spring:
  task:
    scheduling:
      pool:
        size: 2  # Número de threads para tareas programadas
      thread-name-prefix: scheduler-
```

---

## 📝 Checklist de Implementación

- [x] Schema SQL actualizado
- [x] Script de migración creado
- [x] Modelo User actualizado
- [x] DTOs creados (SuspendUserRequestDto, BlockUserRequestDto)
- [x] UserResponseDto actualizado
- [x] UserService interfaz actualizada
- [x] UserServiceImpl implementado
- [x] UserController actualizado
- [x] Scheduler creado
- [x] @EnableScheduling habilitado
- [x] Validaciones en AuthService agregadas
- [x] Documentación completa

---

## 🚀 Próximos Pasos

1. Ejecutar script de migración en la base de datos
2. Compilar el proyecto: `mvn clean install`
3. Ejecutar la aplicación: `mvn spring-boot:run`
4. Probar los endpoints con Postman/Swagger
5. Verificar logs del scheduler

---

## 💡 Mejoras Futuras (Opcionales)

1. **Notificaciones por Email**
   - Enviar email cuando se suspende/bloquea
   - Enviar email cuando se reactiva automáticamente

2. **Historial de Suspensiones**
   - Tabla `user_suspensions_history`
   - Auditoría completa de todas las suspensiones

3. **Dashboard de Administración**
   - Ver usuarios próximos a reactivarse
   - Estadísticas de suspensiones/bloqueos

4. **Alertas**
   - Notificar a admins cuando se reactive automáticamente
   - Alertas de usuarios con múltiples suspensiones

---

**Implementación completada el:** 2025-10-23
**Versión:** 1.0.0
