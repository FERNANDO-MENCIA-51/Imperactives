# Guía de Integración Frontend - API de Autenticación

## Cambios Importantes Implementados

### 1. Inyección Automática de Campos de Auditoría
Los siguientes campos ahora se obtienen **automáticamente** del JWT del usuario autenticado y **NO deben enviarse** en los requests:

- `createdBy` - ID del usuario que crea el registro
- `updatedBy` - ID del usuario que actualiza el registro
- `municipalCode` - Código de municipalidad del usuario
- `assignedBy` - ID del usuario que asigna roles (en asignaciones)

### 2. Campos Opcionales
Los siguientes campos ahora son **opcionales** (pueden ser `null`):

- `areaId` - ID del área (referencia a microservicio externo)
- `positionId` - ID del cargo (referencia a microservicio externo)

---

## 📋 Controladores y Endpoints

### 🔐 AuthController (`/api/v1/auth`)

#### POST `/api/v1/auth/login`
**Descripción:** Autenticación de usuario

**Request Body:**
```json
{
  "username": "string",
  "password": "string"
}
```

**Response:**
```json
{
  "userId": "uuid",
  "username": "string",
  "accessToken": "string",
  "refreshToken": "string",
  "expiresIn": 3600,
  "municipalCode": "uuid"
}
```

**Cambios Frontend:**
- ✅ El response ahora incluye `municipalCode`
- ✅ Guardar el `municipalCode` junto con el token para uso en la UI
- ✅ El token JWT incluye los claims: `userId`, `municipalCode`, `roles`

---

### 👤 UserController (`/api/v1/users`)

#### POST `/api/v1/users`
**Descripción:** Crear nuevo usuario

**Request Body:**
```json
{
  "username": "string",
  "password": "string",
  "personId": "uuid",
  "areaId": "uuid | null",          // ✅ OPCIONAL
  "positionId": "uuid | null",      // ✅ OPCIONAL
  "directManagerId": "uuid | null",
  "status": "ACTIVE | INACTIVE | SUSPENDED",
  "preferences": {}
}
```

**Cambios Frontend:**
- ❌ **NO enviar:** `createdBy`, `updatedBy`, `municipalCode` (se inyectan automáticamente)
- ✅ `areaId` y `positionId` ahora son opcionales
- ✅ Si no tienes el área o cargo, envía `null` o no incluyas el campo

**Response:**
```json
{
  "id": "uuid",
  "username": "string",
  "personId": "uuid",
  "areaId": "uuid | null",
  "positionId": "uuid | null",
  "directManagerId": "uuid | null",
  "municipalCode": "uuid",          // ✅ NUEVO
  "status": "string",
  "lastLogin": "timestamp | null",
  "loginAttempts": 0,
  "blockedUntil": "timestamp | null",
  "preferences": {},
  "createdBy": "uuid",              // ✅ NUEVO
  "createdAt": "timestamp",
  "updatedBy": "uuid | null",       // ✅ NUEVO
  "updatedAt": "timestamp",
  "version": 1
}
```

#### PUT `/api/v1/users/{id}`
**Descripción:** Actualizar usuario

**Request Body:** (igual que POST)

**Cambios Frontend:**
- ❌ **NO enviar:** `updatedBy`, `municipalCode` (se inyectan automáticamente)
- ✅ El `municipalCode` original se mantiene, no se puede cambiar

---

### 👥 PersonController (`/api/v1/persons`)

#### POST `/api/v1/persons`
**Descripción:** Crear nueva persona

**Request Body:**
```json
{
  "documentTypeId": 1,
  "documentNumber": "string",
  "personType": "N | J",
  "firstName": "string",
  "lastName": "string",
  "middleName": "string | null",
  "birthDate": "date | null",
  "gender": "M | F | null",
  "personalPhone": "string | null",
  "workPhone": "string | null",
  "personalEmail": "string | null",
  "address": "string | null"
}
```

**Cambios Frontend:**
- ❌ **NO enviar:** `municipalCode` (se inyecta automáticamente del usuario autenticado)

**Response:**
```json
{
  "id": "uuid",
  "documentTypeId": 1,
  "documentNumber": "string",
  "personType": "N",
  "firstName": "string",
  "lastName": "string",
  "middleName": "string | null",
  "fullName": "string",
  "birthDate": "date | null",
  "age": 30,
  "gender": "M",
  "personalPhone": "string",
  "workPhone": "string",
  "personalEmail": "string",
  "address": "string",
  "municipalCode": "uuid",          // ✅ NUEVO
  "status": true,
  "createdAt": "timestamp",
  "updatedAt": "timestamp"
}
```

---

### 🎭 RoleController (`/api/v1/roles`)

#### POST `/api/v1/roles`
**Descripción:** Crear nuevo rol

**Request Body:**
```json
{
  "name": "string",
  "description": "string | null",
  "isSystem": false,
  "active": true
}
```

**Cambios Frontend:**
- ❌ **NO enviar:** `createdBy`, `municipalCode` (se inyectan automáticamente)

**Response:**
```json
{
  "id": "uuid",
  "name": "string",
  "description": "string",
  "isSystem": false,
  "active": true,
  "createdAt": "timestamp",
  "createdBy": "uuid",              // ✅ NUEVO
  "municipalCode": "uuid"           // ✅ NUEVO
}
```

#### GET `/api/v1/roles`
**Descripción:** Obtener todos los roles

**Query Params:**
- `active` (boolean, opcional): Filtrar por estado activo/inactivo

**Response:** Array de roles con `municipalCode` incluido

---

### 🔑 PermissionController (`/api/v1/permissions`)

#### POST `/api/v1/permissions`
**Descripción:** Crear nuevo permiso

**Request Body:**
```json
{
  "module": "string",
  "action": "string",
  "resource": "string | null",
  "description": "string | null"
}
```

**Cambios Frontend:**
- ❌ **NO enviar:** `createdBy`, `municipalCode` (se inyectan automáticamente)

**Response:**
```json
{
  "id": "uuid",
  "module": "string",
  "action": "string",
  "resource": "string",
  "description": "string",
  "createdAt": "timestamp",
  "createdBy": "uuid",              // ✅ NUEVO
  "status": true,
  "municipalCode": "uuid"           // ✅ NUEVO
}
```

---

### 🔗 AssignmentController (`/api/v1`)

#### POST `/api/v1/users/{userId}/roles/{roleId}`
**Descripción:** Asignar rol a usuario

**Request Body:**
```json
{
  "expirationDate": "date | null",
  "active": true
}
```

**Cambios Frontend:**
- ❌ **NO enviar:** `assignedBy`, `municipalCode` (se inyectan automáticamente del usuario autenticado)
- ✅ Solo envía `expirationDate` y `active`

**Response:**
```json
{
  "userId": "uuid",
  "username": "string",
  "roleId": "uuid",
  "roleName": "string",
  "roleDescription": "string",
  "assignedBy": "uuid",             // ✅ AUTOMÁTICO
  "assignedByUsername": "string",
  "assignedAt": "timestamp",
  "expirationDate": "date | null",
  "active": true,
  "municipalCode": "uuid"           // ✅ NUEVO
}
```

#### GET `/api/v1/users/{userId}/roles`
**Descripción:** Obtener roles asignados a un usuario

**Response:** Array de asignaciones con `municipalCode` incluido

---

#### POST `/api/v1/roles/{roleId}/permissions/{permissionId}`
**Descripción:** Asignar permiso a rol

**Request Body:** No requiere body

**Cambios Frontend:**
- ✅ No enviar ningún body, el `municipalCode` se inyecta automáticamente

**Response:**
```json
{
  "roleId": "uuid",
  "roleName": "string",
  "permissionId": "uuid",
  "module": "string",
  "action": "string",
  "resource": "string",
  "description": "string",
  "createdAt": "timestamp",
  "status": true,
  "municipalCode": "uuid"           // ✅ NUEVO
}
```

#### GET `/api/v1/roles/{roleId}/permissions`
**Descripción:** Obtener permisos asignados a un rol

**Response:** Array de asignaciones con `municipalCode` incluido

---

## 🔧 Implementación en Frontend

### 1. Configuración de Axios/Fetch

```javascript
// Interceptor para incluir el token JWT en todas las peticiones
axios.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('accessToken');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => Promise.reject(error)
);
```

### 2. Manejo del Login

```javascript
// Login
const login = async (username, password) => {
  const response = await axios.post('/api/v1/auth/login', {
    username,
    password
  });
  
  const { accessToken, refreshToken, userId, municipalCode } = response.data;
  
  // Guardar en localStorage
  localStorage.setItem('accessToken', accessToken);
  localStorage.setItem('refreshToken', refreshToken);
  localStorage.setItem('userId', userId);
  localStorage.setItem('municipalCode', municipalCode); // ✅ NUEVO
  
  return response.data;
};
```

### 3. Crear Usuario (Ejemplo)

```javascript
// ❌ ANTES (Incorrecto)
const createUser = async (userData) => {
  const currentUserId = localStorage.getItem('userId');
  const municipalCode = localStorage.getItem('municipalCode');
  
  return axios.post('/api/v1/users', {
    ...userData,
    createdBy: currentUserId,      // ❌ NO ENVIAR
    municipalCode: municipalCode   // ❌ NO ENVIAR
  });
};

// ✅ AHORA (Correcto)
const createUser = async (userData) => {
  return axios.post('/api/v1/users', {
    username: userData.username,
    password: userData.password,
    personId: userData.personId,
    areaId: userData.areaId || null,      // ✅ Opcional
    positionId: userData.positionId || null, // ✅ Opcional
    directManagerId: userData.directManagerId || null,
    status: userData.status || 'ACTIVE',
    preferences: userData.preferences || {}
    // ✅ NO incluir: createdBy, updatedBy, municipalCode
  });
};
```

### 4. Asignar Rol a Usuario (Ejemplo)

```javascript
// ❌ ANTES (Incorrecto)
const assignRole = async (userId, roleId, expirationDate) => {
  const currentUserId = localStorage.getItem('userId');
  const municipalCode = localStorage.getItem('municipalCode');
  
  return axios.post(`/api/v1/users/${userId}/roles/${roleId}`, {
    assignedBy: currentUserId,     // ❌ NO ENVIAR
    municipalCode: municipalCode,  // ❌ NO ENVIAR
    expirationDate,
    active: true
  });
};

// ✅ AHORA (Correcto)
const assignRole = async (userId, roleId, expirationDate) => {
  return axios.post(`/api/v1/users/${userId}/roles/${roleId}`, {
    expirationDate: expirationDate || null,
    active: true
    // ✅ NO incluir: assignedBy, municipalCode
  });
};
```

### 5. Asignar Permiso a Rol (Ejemplo)

```javascript
// ✅ CORRECTO - No requiere body
const assignPermission = async (roleId, permissionId) => {
  return axios.post(`/api/v1/roles/${roleId}/permissions/${permissionId}`);
  // ✅ Sin body, el municipalCode se inyecta automáticamente
};
```

---

## 📊 Mostrar Datos en la UI

### Ejemplo: Tabla de Usuarios

```javascript
// Los datos ahora incluyen municipalCode
const UserTable = ({ users }) => {
  return (
    <table>
      <thead>
        <tr>
          <th>Username</th>
          <th>Estado</th>
          <th>Municipalidad</th>  {/* ✅ NUEVO */}
          <th>Creado Por</th>      {/* ✅ NUEVO */}
          <th>Fecha Creación</th>
        </tr>
      </thead>
      <tbody>
        {users.map(user => (
          <tr key={user.id}>
            <td>{user.username}</td>
            <td>{user.status}</td>
            <td>{user.municipalCode}</td>  {/* ✅ NUEVO */}
            <td>{user.createdBy}</td>      {/* ✅ NUEVO */}
            <td>{formatDate(user.createdAt)}</td>
          </tr>
        ))}
      </tbody>
    </table>
  );
};
```

---

## ⚠️ Errores Comunes a Evitar

### 1. ❌ Enviar campos de auditoría manualmente
```javascript
// ❌ MAL
axios.post('/api/v1/users', {
  username: 'test',
  createdBy: currentUserId,  // ❌ NO HACER ESTO
  municipalCode: municipalCode // ❌ NO HACER ESTO
});
```

### 2. ❌ No incluir el token JWT
```javascript
// ❌ MAL - Sin token
axios.post('/api/v1/users', userData);

// ✅ BIEN - Con token en el header
axios.post('/api/v1/users', userData, {
  headers: { Authorization: `Bearer ${token}` }
});
```

### 3. ❌ Enviar areaId/positionId como string vacío
```javascript
// ❌ MAL
areaId: ''  // Enviar string vacío

// ✅ BIEN
areaId: null  // Enviar null o no incluir el campo
```

---

## 🔄 Migración de Código Existente

### Checklist de Migración

- [ ] Remover `createdBy` de todos los formularios de creación
- [ ] Remover `updatedBy` de todos los formularios de actualización
- [ ] Remover `municipalCode` de todos los formularios
- [ ] Remover `assignedBy` del formulario de asignación de roles
- [ ] Actualizar interfaces/types para incluir `municipalCode` en responses
- [ ] Actualizar tablas/listas para mostrar `municipalCode`
- [ ] Hacer `areaId` y `positionId` opcionales en formularios de usuario
- [ ] Actualizar validaciones de formularios
- [ ] Probar todos los flujos de creación/actualización

---

## 📝 Notas Adicionales

1. **Multi-tenancy:** El `municipalCode` permite que múltiples municipalidades usen el mismo sistema de forma aislada.

2. **Auditoría:** Los campos `createdBy` y `updatedBy` ahora se registran automáticamente para trazabilidad.

3. **Seguridad:** No es posible falsificar quién creó o modificó un registro, ya que se obtiene del JWT.

4. **Bootstrap:** El sistema usa UUID `00000000-0000-0000-0000-000000000000` como fallback para el primer usuario.

5. **Tokens JWT:** Incluyen los claims: `userId`, `username`, `municipalCode`, `roles`, `type`

---

## 🆘 Soporte

Si encuentras algún problema durante la integración, verifica:

1. ✅ El token JWT está siendo enviado correctamente
2. ✅ No estás enviando campos de auditoría manualmente
3. ✅ Los campos opcionales se envían como `null` y no como strings vacíos
4. ✅ El token no ha expirado (1 hora de validez)

---

**Última actualización:** 2025-10-23
**Versión API:** v1
