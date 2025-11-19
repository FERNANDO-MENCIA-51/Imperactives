# 📘 Guía Completa de API - Frontend Integration

## 🎯 Resumen de Cambios Importantes

### Campos Automáticos (NO enviar en requests)
- `createdBy` - Se obtiene del JWT
- `updatedBy` - Se obtiene del JWT
- `municipalCode` - Se obtiene del JWT
- `assignedBy` - Se obtiene del JWT (en asignaciones)
- `suspendedBy` - Se obtiene del JWT (en suspensiones)

### Campos Opcionales
- `areaId` - Puede ser `null`
- `positionId` - Puede ser `null`

### Nuevos Campos en Responses
- `blockReason` - Motivo del bloqueo
- `blockStart` - Fecha inicio del bloqueo
- `blockedUntil` - Fecha fin del bloqueo
- `suspensionReason` - Motivo de la suspensión
- `suspensionStart` - Fecha inicio de la suspensión
- `suspensionEnd` - Fecha fin de la suspensión
- `suspendedBy` - Quién suspendió al usuario

---

## 🔐 Autenticación

### POST `/api/v1/auth/login`

**Request:**
```json
{
  "username": "dgonzales",
  "password": "SuperAdmin"
}
```

**Response Exitoso:**
```json
{
  "userId": "uuid",
  "username": "dgonzales",
  "accessToken": "eyJhbGciOiJIUzI1NiIs...",
  "refreshToken": "eyJhbGciOiJIUzI1NiIs...",
  "tokenType": "Bearer",
  "expiresIn": 3600,
  "municipalCode": "uuid",
  "status": "ACTIVE",
  "roles": ["SUPER_ADMIN"],
  "loginTime": "2025-10-23T10:00:00"
}
```

**Errores Posibles:**

1. **Credenciales Inválidas:**
```json
{
  "error": "Credenciales inválidas"
}
```

2. **Usuario Bloqueado (3 intentos fallidos):**
```json
{
  "error": "Usuario bloqueado hasta: 2025-10-24T10:00:00. Motivo: Cuenta bloqueada por 3 intentos fallidos de inicio de sesión"
}
```

3. **Usuario Suspendido:**
```json
{
  "error": "Usuario suspendido hasta: 2025-12-31T23:59:59. Motivo: Violación de políticas de uso"
}
```

4. **Usuario Inactivo:**
```json
{
  "error": "Usuario inactivo"
}
```

---

## 👤 Usuarios

### POST `/api/v1/users` - Crear Usuario

**Request:**
```json
{
  "username": "jperez",
  "password": "Password123!",
  "personId": "uuid",
  "areaId": null,
  "positionId": null,
  "directManagerId": "uuid",
  "status": "ACTIVE",
  "preferences": {}
}
```

**❌ NO ENVIAR:**
- `createdBy` (automático)
- `updatedBy` (automático)
- `municipalCode` (automático)

**Response:**
```json
{
  "id": "uuid",
  "username": "jperez",
  "personId": "uuid",
  "areaId": null,
  "positionId": null,
  "directManagerId": "uuid",
  "municipalCode": "uuid",
  "status": "ACTIVE",
  "lastLogin": null,
  "loginAttempts": 0,
  "blockedUntil": null,
  "blockReason": null,
  "blockStart": null,
  "suspensionReason": null,
  "suspensionStart": null,
  "suspensionEnd": null,
  "suspendedBy": null,
  "preferences": {},
  "createdBy": "uuid",
  "createdAt": "2025-10-23T10:00:00",
  "updatedBy": null,
  "updatedAt": "2025-10-23T10:00:00",
  "version": 1
}
```

### GET `/api/v1/users` - Listar Usuarios

**Query Params:**
- `status` (opcional): ACTIVE, INACTIVE, SUSPENDED
- `areaId` (opcional): UUID
- `positionId` (opcional): UUID
- `managerId` (opcional): UUID
- `page` (opcional): número de página
- `size` (opcional): tamaño de página

**Response:**
```json
[
  {
    "id": "uuid",
    "username": "jperez",
    "status": "ACTIVE",
    "municipalCode": "uuid",
    "blockedUntil": null,
    "suspensionEnd": null,
    ...
  }
]
```

### PATCH `/api/v1/users/{id}/suspend` - Suspender Usuario

**Request:**
```json
{
  "reason": "Violación de políticas de uso",
  "suspensionEnd": "2025-12-31T23:59:59"
}
```

**❌ NO ENVIAR:**
- `suspendedBy` (automático del JWT)

**Response:**
```json
{
  "id": "uuid",
  "username": "jperez",
  "status": "SUSPENDED",
  "suspensionReason": "Violación de políticas de uso",
  "suspensionStart": "2025-10-23T10:00:00",
  "suspensionEnd": "2025-12-31T23:59:59",
  "suspendedBy": "uuid-admin",
  ...
}
```

### PATCH `/api/v1/users/{id}/block` - Bloquear Usuario

**Request (Opción 1 - Fecha específica):**
```json
{
  "reason": "Actividad sospechosa",
  "blockedUntil": "2025-10-24T10:00:00"
}
```

**Request (Opción 2 - Duración en horas):**
```json
{
  "reason": "Múltiples intentos fallidos",
  "durationHours": 48
}
```

**Response:**
```json
{
  "id": "uuid",
  "username": "jperez",
  "blockedUntil": "2025-10-24T10:00:00",
  "blockReason": "Actividad sospechosa",
  "blockStart": "2025-10-23T10:00:00",
  ...
}
```

### PATCH `/api/v1/users/{id}/unblock` - Desbloquear Usuario

**Request:** No requiere body

**Response:**
```json
{
  "id": "uuid",
  "username": "jperez",
  "blockedUntil": null,
  "blockReason": null,
  "blockStart": null,
  "loginAttempts": 0,
  ...
}
```

---

## 👥 Personas

### POST `/api/v1/persons` - Crear Persona

**Request:**
```json
{
  "documentTypeId": 1,
  "documentNumber": "12345678",
  "personType": "N",
  "firstName": "Juan",
  "lastName": "Pérez",
  "middleName": "Carlos",
  "birthDate": "1990-01-15",
  "gender": "M",
  "personalPhone": "987654321",
  "workPhone": "012345678",
  "personalEmail": "juan@email.com",
  "address": "Av. Principal 123"
}
```

**❌ NO ENVIAR:**
- `municipalCode` (automático)

**Response:**
```json
{
  "id": "uuid",
  "documentTypeId": 1,
  "documentNumber": "12345678",
  "personType": "N",
  "firstName": "Juan",
  "lastName": "Pérez",
  "middleName": "Carlos",
  "fullName": "Juan Carlos Pérez",
  "birthDate": "1990-01-15",
  "age": 35,
  "gender": "M",
  "personalPhone": "987654321",
  "workPhone": "012345678",
  "personalEmail": "juan@email.com",
  "address": "Av. Principal 123",
  "municipalCode": "uuid",
  "status": true,
  "createdAt": "2025-10-23T10:00:00",
  "updatedAt": "2025-10-23T10:00:00"
}
```

---

## 🎭 Roles

### POST `/api/v1/roles` - Crear Rol

**Request:**
```json
{
  "name": "MANAGER",
  "description": "Gerente de área",
  "isSystem": false,
  "active": true
}
```

**❌ NO ENVIAR:**
- `createdBy` (automático)
- `municipalCode` (automático)

**Response:**
```json
{
  "id": "uuid",
  "name": "MANAGER",
  "description": "Gerente de área",
  "isSystem": false,
  "active": true,
  "createdAt": "2025-10-23T10:00:00",
  "createdBy": "uuid",
  "municipalCode": "uuid"
}
```

### GET `/api/v1/roles` - Listar Roles

**Query Params:**
- `active` (opcional): true/false

**Response:**
```json
[
  {
    "id": "uuid",
    "name": "SUPER_ADMIN",
    "description": "Acceso total al sistema",
    "isSystem": true,
    "active": true,
    "municipalCode": "uuid",
    ...
  }
]
```

---

## 🔑 Permisos

### POST `/api/v1/permissions` - Crear Permiso

**Request:**
```json
{
  "module": "users",
  "action": "write",
  "resource": "*",
  "description": "Crear y editar usuarios"
}
```

**❌ NO ENVIAR:**
- `createdBy` (automático)
- `municipalCode` (automático)

**Response:**
```json
{
  "id": "uuid",
  "module": "users",
  "action": "write",
  "resource": "*",
  "description": "Crear y editar usuarios",
  "createdAt": "2025-10-23T10:00:00",
  "createdBy": "uuid",
  "status": true,
  "municipalCode": "uuid"
}
```

---

## 🔗 Asignaciones

### POST `/api/v1/users/{userId}/roles/{roleId}` - Asignar Rol a Usuario

**Request:**
```json
{
  "expirationDate": "2025-12-31",
  "active": true
}
```

**❌ NO ENVIAR:**
- `assignedBy` (automático del JWT)
- `municipalCode` (automático del JWT)

**Response:**
```json
{
  "userId": "uuid",
  "username": "jperez",
  "roleId": "uuid",
  "roleName": "MANAGER",
  "roleDescription": "Gerente de área",
  "assignedBy": "uuid-admin",
  "assignedByUsername": "dgonzales",
  "assignedAt": "2025-10-23T10:00:00",
  "expirationDate": "2025-12-31",
  "active": true,
  "municipalCode": "uuid"
}
```

### GET `/api/v1/users/{userId}/roles` - Obtener Roles de Usuario

**Response:**
```json
[
  {
    "userId": "uuid",
    "username": "jperez",
    "roleId": "uuid",
    "roleName": "MANAGER",
    "assignedBy": "uuid-admin",
    "assignedByUsername": "dgonzales",
    "assignedAt": "2025-10-23T10:00:00",
    "expirationDate": "2025-12-31",
    "active": true,
    "municipalCode": "uuid"
  }
]
```

### POST `/api/v1/roles/{roleId}/permissions/{permissionId}` - Asignar Permiso a Rol

**Request:** No requiere body

**❌ NO ENVIAR:**
- `municipalCode` (automático del JWT)

**Response:**
```json
{
  "roleId": "uuid",
  "roleName": "MANAGER",
  "permissionId": "uuid",
  "module": "users",
  "action": "write",
  "resource": "*",
  "description": "Crear y editar usuarios",
  "createdAt": "2025-10-23T10:00:00",
  "status": true,
  "municipalCode": "uuid"
}
```

---

## 💻 Implementación en JavaScript/TypeScript

### Configuración de Axios

```javascript
import axios from 'axios';

const api = axios.create({
  baseURL: 'http://localhost:5002/api/v1',
  headers: {
    'Content-Type': 'application/json'
  }
});

// Interceptor para agregar token
api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('accessToken');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => Promise.reject(error)
);

// Interceptor para manejar errores
api.interceptors.response.use(
  (response) => response,
  async (error) => {
    const originalRequest = error.config;
    
    // Si el token expiró, intentar renovar
    if (error.response?.status === 401 && !originalRequest._retry) {
      originalRequest._retry = true;
      
      try {
        const refreshToken = localStorage.getItem('refreshToken');
        const { data } = await axios.post('/api/v1/auth/refresh', { refreshToken });
        
        localStorage.setItem('accessToken', data.accessToken);
        localStorage.setItem('refreshToken', data.refreshToken);
        
        originalRequest.headers.Authorization = `Bearer ${data.accessToken}`;
        return api(originalRequest);
      } catch (refreshError) {
        // Redirigir al login
        localStorage.clear();
        window.location.href = '/login';
        return Promise.reject(refreshError);
      }
    }
    
    return Promise.reject(error);
  }
);

export default api;
```

### Servicio de Autenticación

```javascript
export const authService = {
  async login(username, password) {
    try {
      const { data } = await api.post('/auth/login', { username, password });
      
      // Guardar tokens y datos del usuario
      localStorage.setItem('accessToken', data.accessToken);
      localStorage.setItem('refreshToken', data.refreshToken);
      localStorage.setItem('userId', data.userId);
      localStorage.setItem('username', data.username);
      localStorage.setItem('municipalCode', data.municipalCode);
      localStorage.setItem('roles', JSON.stringify(data.roles));
      
      return data;
    } catch (error) {
      // Manejar diferentes tipos de errores
      if (error.response?.data?.error) {
        throw new Error(error.response.data.error);
      }
      throw error;
    }
  },
  
  async logout() {
    const token = localStorage.getItem('accessToken');
    if (token) {
      await api.post('/auth/logout', { token });
    }
    localStorage.clear();
  },
  
  async refreshToken() {
    const refreshToken = localStorage.getItem('refreshToken');
    const { data } = await api.post('/auth/refresh', { refreshToken });
    
    localStorage.setItem('accessToken', data.accessToken);
    localStorage.setItem('refreshToken', data.refreshToken);
    
    return data;
  }
};
```

### Servicio de Usuarios

```javascript
export const userService = {
  async create(userData) {
    const { data } = await api.post('/users', {
      username: userData.username,
      password: userData.password,
      personId: userData.personId,
      areaId: userData.areaId || null,
      positionId: userData.positionId || null,
      directManagerId: userData.directManagerId || null,
      status: userData.status || 'ACTIVE',
      preferences: userData.preferences || {}
      // ❌ NO incluir: createdBy, updatedBy, municipalCode
    });
    return data;
  },
  
  async getAll(filters = {}) {
    const { data } = await api.get('/users', { params: filters });
    return data;
  },
  
  async getById(id) {
    const { data } = await api.get(`/users/${id}`);
    return data;
  },
  
  async update(id, userData) {
    const { data } = await api.put(`/users/${id}`, userData);
    return data;
  },
  
  async suspend(id, reason, suspensionEnd) {
    const { data } = await api.patch(`/users/${id}/suspend`, {
      reason,
      suspensionEnd
      // ❌ NO incluir: suspendedBy
    });
    return data;
  },
  
  async block(id, reason, options = {}) {
    const { data } = await api.patch(`/users/${id}/block`, {
      reason,
      blockedUntil: options.blockedUntil,
      durationHours: options.durationHours
    });
    return data;
  },
  
  async unblock(id) {
    const { data } = await api.patch(`/users/${id}/unblock`);
    return data;
  }
};
```

### Servicio de Asignaciones

```javascript
export const assignmentService = {
  async assignRole(userId, roleId, options = {}) {
    const { data } = await api.post(`/users/${userId}/roles/${roleId}`, {
      expirationDate: options.expirationDate || null,
      active: options.active !== undefined ? options.active : true
      // ❌ NO incluir: assignedBy, municipalCode
    });
    return data;
  },
  
  async removeRole(userId, roleId) {
    await api.delete(`/users/${userId}/roles/${roleId}`);
  },
  
  async getUserRoles(userId) {
    const { data } = await api.get(`/users/${userId}/roles`);
    return data;
  },
  
  async assignPermission(roleId, permissionId) {
    const { data } = await api.post(`/roles/${roleId}/permissions/${permissionId}`);
    // ❌ Sin body, municipalCode se inyecta automáticamente
    return data;
  },
  
  async removePermission(roleId, permissionId) {
    await api.delete(`/roles/${roleId}/permissions/${permissionId}`);
  },
  
  async getRolePermissions(roleId) {
    const { data } = await api.get(`/roles/${roleId}/permissions`);
    return data;
  }
};
```

---

## 🎨 Componentes de UI (Ejemplos React)

### Componente de Login

```jsx
import { useState } from 'react';
import { authService } from './services/authService';

function LoginForm() {
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  
  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);
    
    try {
      const response = await authService.login(username, password);
      // Redirigir al dashboard
      window.location.href = '/dashboard';
    } catch (err) {
      // Mostrar error específico
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };
  
  return (
    <form onSubmit={handleSubmit}>
      {error && (
        <div className="alert alert-danger">
          {error}
        </div>
      )}
      
      <input
        type="text"
        value={username}
        onChange={(e) => setUsername(e.target.value)}
        placeholder="Usuario"
        required
      />
      
      <input
        type="password"
        value={password}
        onChange={(e) => setPassword(e.target.value)}
        placeholder="Contraseña"
        required
      />
      
      <button type="submit" disabled={loading}>
        {loading ? 'Iniciando sesión...' : 'Iniciar Sesión'}
      </button>
    </form>
  );
}
```

### Componente de Suspensión de Usuario

```jsx
import { useState } from 'react';
import { userService } from './services/userService';

function SuspendUserModal({ userId, onClose, onSuccess }) {
  const [reason, setReason] = useState('');
  const [suspensionEnd, setSuspensionEnd] = useState('');
  const [loading, setLoading] = useState(false);
  
  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);
    
    try {
      await userService.suspend(userId, reason, suspensionEnd);
      onSuccess();
      onClose();
    } catch (error) {
      alert('Error al suspender usuario: ' + error.message);
    } finally {
      setLoading(false);
    }
  };
  
  return (
    <div className="modal">
      <h2>Suspender Usuario</h2>
      <form onSubmit={handleSubmit}>
        <div>
          <label>Motivo:</label>
          <textarea
            value={reason}
            onChange={(e) => setReason(e.target.value)}
            required
            maxLength={500}
          />
        </div>
        
        <div>
          <label>Suspender hasta:</label>
          <input
            type="datetime-local"
            value={suspensionEnd}
            onChange={(e) => setSuspensionEnd(e.target.value)}
            required
            min={new Date().toISOString().slice(0, 16)}
          />
        </div>
        
        <button type="submit" disabled={loading}>
          {loading ? 'Suspendiendo...' : 'Suspender'}
        </button>
        <button type="button" onClick={onClose}>
          Cancelar
        </button>
      </form>
    </div>
  );
}
```

### Tabla de Usuarios con Estados

```jsx
function UserTable({ users }) {
  const getUserStatus = (user) => {
    if (user.blockedUntil && new Date(user.blockedUntil) > new Date()) {
      return {
        label: 'Bloqueado',
        class: 'badge-danger',
        tooltip: `Hasta: ${new Date(user.blockedUntil).toLocaleString()}\nMotivo: ${user.blockReason}`
      };
    }
    
    if (user.status === 'SUSPENDED') {
      return {
        label: 'Suspendido',
        class: 'badge-warning',
        tooltip: user.suspensionEnd 
          ? `Hasta: ${new Date(user.suspensionEnd).toLocaleString()}\nMotivo: ${user.suspensionReason}`
          : `Motivo: ${user.suspensionReason}`
      };
    }
    
    if (user.status === 'ACTIVE') {
      return {
        label: 'Activo',
        class: 'badge-success',
        tooltip: null
      };
    }
    
    return {
      label: 'Inactivo',
      class: 'badge-secondary',
      tooltip: null
    };
  };
  
  return (
    <table>
      <thead>
        <tr>
          <th>Usuario</th>
          <th>Estado</th>
          <th>Intentos Fallidos</th>
          <th>Último Login</th>
          <th>Acciones</th>
        </tr>
      </thead>
      <tbody>
        {users.map(user => {
          const status = getUserStatus(user);
          return (
            <tr key={user.id}>
              <td>{user.username}</td>
              <td>
                <span 
                  className={`badge ${status.class}`}
                  title={status.tooltip}
                >
                  {status.label}
                </span>
              </td>
              <td>
                {user.loginAttempts > 0 && (
                  <span className="text-warning">
                    {user.loginAttempts}/3
                  </span>
                )}
              </td>
              <td>
                {user.lastLogin 
                  ? new Date(user.lastLogin).toLocaleString()
                  : 'Nunca'}
              </td>
              <td>
                {/* Botones de acción */}
              </td>
            </tr>
          );
        })}
      </tbody>
    </table>
  );
}
```

---

## ⚠️ Errores Comunes y Soluciones

### 1. Error: "Cannot invoke getUsername() because user is null"

**Causa:** Intentando enviar `createdBy`, `updatedBy` o `municipalCode` manualmente

**Solución:** Remover estos campos del request body

### 2. Error: "Token has expired"

**Causa:** El access token expiró (1 hora de validez)

**Solución:** Usar el refresh token para obtener uno nuevo

### 3. Error: "Usuario bloqueado hasta..."

**Causa:** 3 intentos fallidos de login

**Solución:** 
- Esperar 24 horas
- O que un admin desbloquee con `/users/{id}/unblock`

### 4. Error: "Usuario suspendido hasta..."

**Causa:** Usuario suspendido administrativamente

**Solución:**
- Esperar hasta la fecha de fin
- O que un admin reactive manualmente

---

## 📊 Estados de Usuario

| Estado | Descripción | Puede hacer login | Acción |
|--------|-------------|-------------------|--------|
| `ACTIVE` | Usuario activo | ✅ Sí | Normal |
| `ACTIVE` + bloqueado | Bloqueado temporalmente | ❌ No | Esperar o desbloquear |
| `SUSPENDED` | Suspendido | ❌ No | Esperar o reactivar |
| `INACTIVE` | Eliminado | ❌ No | Restaurar |

---

## 🔄 Flujos Completos

### Flujo de Login con Manejo de Errores

```javascript
async function loginFlow(username, password) {
  try {
    const response = await authService.login(username, password);
    
    // Login exitoso
    console.log('Bienvenido:', response.username);
    console.log('Roles:', response.roles);
    
    // Redirigir según rol
    if (response.roles.includes('SUPER_ADMIN')) {
      window.location.href = '/admin/dashboard';
    } else {
      window.location.href = '/dashboard';
    }
    
  } catch (error) {
    const errorMessage = error.message;
    
    if (errorMessage.includes('bloqueado')) {
      // Usuario bloqueado por intentos fallidos
      showError('Tu cuenta ha sido bloqueada por seguridad. Intenta nuevamente en 24 horas.');
    } else if (errorMessage.includes('suspendido')) {
      // Usuario suspendido administrativamente
      showError('Tu cuenta ha sido suspendida. Contacta al administrador.');
    } else if (errorMessage.includes('inactivo')) {
      // Usuario eliminado
      showError('Tu cuenta está inactiva. Contacta al administrador.');
    } else {
      // Credenciales inválidas
      showError('Usuario o contraseña incorrectos.');
    }
  }
}
```

---

## 📝 Checklist de Integración

- [ ] Configurar Axios con interceptors
- [ ] Implementar servicio de autenticación
- [ ] Implementar servicios de usuarios, roles, permisos
- [ ] Remover campos automáticos de formularios
- [ ] Hacer campos opcionales (areaId, positionId)
- [ ] Agregar manejo de errores específicos
- [ ] Mostrar estados de usuario en UI
- [ ] Implementar renovación automática de tokens
- [ ] Agregar tooltips con motivos de bloqueo/suspensión
- [ ] Probar flujo completo de login
- [ ] Probar suspensión/bloqueo de usuarios
- [ ] Probar asignación de roles y permisos

---

**Última actualización:** 2025-10-23  
**Versión API:** v1  
**Docker Hub:** [henrylunazco/vg-ms-authetication-service](https://hub.docker.com/r/henrylunazco/vg-ms-authetication-service)
