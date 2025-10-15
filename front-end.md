# 🔐 Authentication Service - Documentación API para Frontend

## 📋 Información General

**Microservicio:** Authentication Service  
**URL Base:** `http://localhost:5002`  
**Versión API:** v1  
**Tecnología:** Spring Boot 3.5.6 + WebFlux (Reactivo)  
**Base de Datos:** PostgreSQL  
**Documentación Swagger:** `http://localhost:5002/swagger-ui.html`

---

## 🚀 Inicio Rápido

### Credenciales de Prueba

```
Usuario: admin
Contraseña: admin123
```

### Flujo Básico de Autenticación

1. **Login** → Obtener tokens
2. **Usar Access Token** en todas las peticiones
3. **Refresh Token** cuando expire el access token
4. **Logout** al cerrar sesión

---

## 🔑 Autenticación

### 1. Login

Autentica un usuario y obtiene los tokens JWT.

**Endpoint:** `POST /api/v1/auth/login`

**Request:**

```json
{
  "username": "admin",
  "password": "admin123"
}
```

**Response (200 OK):**

```json
{
  "accessToken": "eyJhbGciOiJIUzUxMiJ9...",
  "refreshToken": "eyJhbGciOiJIUzUxMiJ9...",
  "tokenType": "Bearer",
  "expiresIn": 3600,
  "userId": "00000000-0000-0000-0000-000000000001",
  "username": "superadmin",
  "status": "ACTIVE",
  "roles": ["SUPER_ADMIN"],
  "loginTime": "2025-01-08T10:00:00"
}
```

**Ejemplo con Fetch:**

```javascript
const login = async (username, password) => {
  const response = await fetch("http://localhost:5002/api/v1/auth/login", {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
    },
    body: JSON.stringify({ username, password }),
  });

  if (!response.ok) {
    throw new Error("Credenciales inválidas");
  }

  const data = await response.json();

  // Guardar tokens en localStorage
  localStorage.setItem("accessToken", data.accessToken);
  localStorage.setItem("refreshToken", data.refreshToken);
  localStorage.setItem(
    "user",
    JSON.stringify({
      userId: data.userId,
      username: data.username,
      roles: data.roles,
    })
  );

  return data;
};
```

**Ejemplo con Axios:**

```javascript
import axios from "axios";

const login = async (username, password) => {
  try {
    const response = await axios.post(
      "http://localhost:5002/api/v1/auth/login",
      {
        username,
        password,
      }
    );

    const { accessToken, refreshToken, userId, username, roles } =
      response.data;

    // Guardar tokens
    localStorage.setItem("accessToken", accessToken);
    localStorage.setItem("refreshToken", refreshToken);
    localStorage.setItem("user", JSON.stringify({ userId, username, roles }));

    return response.data;
  } catch (error) {
    console.error("Error en login:", error.response?.data);
    throw error;
  }
};
```

---

### 2. Logout

Invalida el token actual del usuario.

**Endpoint:** `POST /api/v1/auth/logout`

**Headers:**

```
Authorization: Bearer {accessToken}
```

**Response (200 OK):**

```
"Logout exitoso"
```

**Ejemplo:**

```javascript
const logout = async () => {
  const token = localStorage.getItem("accessToken");

  await fetch("http://localhost:5002/api/v1/auth/logout", {
    method: "POST",
    headers: {
      Authorization: `Bearer ${token}`,
    },
  });

  // Limpiar localStorage
  localStorage.removeItem("accessToken");
  localStorage.removeItem("refreshToken");
  localStorage.removeItem("user");
};
```

---

### 3. Refresh Token

Renueva el access token usando el refresh token.

**Endpoint:** `POST /api/v1/auth/refresh`

**Request:**

```json
{
  "refreshToken": "eyJhbGciOiJIUzUxMiJ9..."
}
```

**Response (200 OK):**

```json
{
  "accessToken": "eyJhbGciOiJIUzUxMiJ9...",
  "tokenType": "Bearer",
  "expiresIn": 3600
}
```

**Ejemplo:**

```javascript
const refreshAccessToken = async () => {
  const refreshToken = localStorage.getItem("refreshToken");

  const response = await fetch("http://localhost:5002/api/v1/auth/refresh", {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
    },
    body: JSON.stringify({ refreshToken }),
  });

  if (!response.ok) {
    // Refresh token expirado, redirigir a login
    window.location.href = "/login";
    return;
  }

  const data = await response.json();
  localStorage.setItem("accessToken", data.accessToken);

  return data.accessToken;
};
```

---

### 4. Validar Token

Verifica si un token es válido.

**Endpoint:** `POST /api/v1/auth/validate`

**Headers:**

```
Authorization: Bearer {accessToken}
```

**Response (200 OK):**

```json
true
```

---

## 👤 Gestión de Usuarios

### 1. Crear Usuario

**Endpoint:** `POST /api/v1/users`

**Headers:**

```
Authorization: Bearer {accessToken}
Content-Type: application/json
```

**Request:**

```json
{
  "username": "jperez",
  "password": "Password@123",
  "personId": "uuid-de-persona",
  "areaId": "uuid-de-area",
  "positionId": "uuid-de-posicion",
  "directManagerId": "uuid-de-manager",
  "status": "ACTIVE",
  "createdBy": "uuid-usuario-creador"
}
```

**Response (201 Created):**

```json
{
  "id": "uuid-generado",
  "username": "jperez",
  "personId": "uuid-de-persona",
  "areaId": "uuid-de-area",
  "positionId": "uuid-de-posicion",
  "directManagerId": "uuid-de-manager",
  "status": "ACTIVE",
  "loginAttempts": 0,
  "createdAt": "2025-01-08T10:00:00",
  "version": 1
}
```

**Ejemplo:**

```javascript
const createUser = async (userData) => {
  const token = localStorage.getItem("accessToken");

  const response = await fetch("http://localhost:5002/api/v1/users", {
    method: "POST",
    headers: {
      Authorization: `Bearer ${token}`,
      "Content-Type": "application/json",
    },
    body: JSON.stringify(userData),
  });

  return await response.json();
};
```

---

### 2. Obtener Todos los Usuarios

**Endpoint:** `GET /api/v1/users`

**Headers:**

```
Authorization: Bearer {accessToken}
```

**Response (200 OK):**

```json
[
  {
    "id": "uuid",
    "username": "jperez",
    "personId": "uuid",
    "status": "ACTIVE",
    "lastLogin": "2025-01-08T10:00:00",
    "createdAt": "2025-01-08T09:00:00"
  }
]
```

**Ejemplo:**

```javascript
const getAllUsers = async () => {
  const token = localStorage.getItem("accessToken");

  const response = await fetch("http://localhost:5002/api/v1/users", {
    headers: {
      Authorization: `Bearer ${token}`,
    },
  });

  return await response.json();
};
```

---

### 3. Obtener Usuario por ID

**Endpoint:** `GET /api/v1/users/{id}`

**Ejemplo:**

```javascript
const getUserById = async (userId) => {
  const token = localStorage.getItem("accessToken");

  const response = await fetch(`http://localhost:5002/api/v1/users/${userId}`, {
    headers: {
      Authorization: `Bearer ${token}`,
    },
  });

  return await response.json();
};
```

---

### 4. Obtener Usuario por Username

**Endpoint:** `GET /api/v1/users/username/{username}`

**Ejemplo:**

```javascript
const getUserByUsername = async (username) => {
  const token = localStorage.getItem("accessToken");

  const response = await fetch(
    `http://localhost:5002/api/v1/users/username/${username}`,
    {
      headers: {
        Authorization: `Bearer ${token}`,
      },
    }
  );

  return await response.json();
};
```

---

### 5. Verificar si Existe Username

**Endpoint:** `GET /api/v1/users/exists/{username}`

**Response:** `true` o `false`

---

### 6. Obtener Usuarios con Paginación

**Endpoint:** `GET /api/v1/users?page={page}&size={size}`

**Parámetros:**

- `page`: Número de página (default: 0)
- `size`: Tamaño de página (default: 10)

**Ejemplo:**

```javascript
const getUsersPaginated = async (page = 0, size = 10) => {
  const token = localStorage.getItem("accessToken");

  const response = await fetch(
    `http://localhost:5002/api/v1/users?page=${page}&size=${size}`,
    {
      headers: {
        Authorization: `Bearer ${token}`,
      },
    }
  );

  return await response.json();
};
```

---

### 7. Actualizar Usuario

**Endpoint:** `PUT /api/v1/users/{id}`

**Request:**

```json
{
  "username": "jperez_updated",
  "personId": "uuid-persona",
  "areaId": "uuid-area",
  "positionId": "uuid-posicion",
  "directManagerId": "uuid-manager",
  "status": "ACTIVE",
  "updatedBy": "uuid-usuario-actualizador"
}
```

**Ejemplo:**

```javascript
const updateUser = async (userId, userData) => {
  const token = localStorage.getItem("accessToken");

  const response = await fetch(`http://localhost:5002/api/v1/users/${userId}`, {
    method: "PUT",
    headers: {
      Authorization: `Bearer ${token}`,
      "Content-Type": "application/json",
    },
    body: JSON.stringify(userData),
  });

  return await response.json();
};
```

---

### 8. Suspender Usuario

**Endpoint:** `PATCH /api/v1/users/{id}/suspend`

**Query Parameters:**

- `updatedBy`: UUID del usuario que realiza la acción

**Ejemplo:**

```javascript
const suspendUser = async (userId, updatedBy) => {
  const token = localStorage.getItem("accessToken");

  const response = await fetch(
    `http://localhost:5002/api/v1/users/${userId}/suspend?updatedBy=${updatedBy}`,
    {
      method: "PATCH",
      headers: {
        Authorization: `Bearer ${token}`,
      },
    }
  );

  return await response.json();
};
```

---

### 9. Bloquear Usuario

**Endpoint:** `PATCH /api/v1/users/{id}/block`

---

### 10. Desbloquear Usuario

**Endpoint:** `PATCH /api/v1/users/{id}/unblock`

---

### 11. Eliminar Usuario (Lógico)

**Endpoint:** `DELETE /api/v1/users/{id}`

**Query Parameters:**

- `updatedBy`: UUID del usuario que realiza la eliminación

**Ejemplo:**

```javascript
const deleteUser = async (userId, updatedBy) => {
  const token = localStorage.getItem("accessToken");

  const response = await fetch(
    `http://localhost:5002/api/v1/users/${userId}?updatedBy=${updatedBy}`,
    {
      method: "DELETE",
      headers: {
        Authorization: `Bearer ${token}`,
      },
    }
  );

  return await response.text(); // Retorna mensaje de confirmación
};
```

---

### 12. Restaurar Usuario

**Endpoint:** `PATCH /api/v1/users/{id}/restore`

**Query Parameters:**

- `updatedBy`: UUID del usuario que realiza la restauración

---

## 👥 Gestión de Personas

### 1. Crear Persona

**Endpoint:** `POST /api/v1/persons`

**Request:**

```json
{
  "documentTypeId": 1,
  "documentNumber": "12345678",
  "firstName": "Juan",
  "lastName": "Pérez",
  "middleName": "Carlos",
  "birthDate": "1990-05-15",
  "gender": "M",
  "personalPhone": "+51987654321",
  "workPhone": "+5112345678",
  "personalEmail": "juan.perez@email.com",
  "address": "Av. Principal 123, Lima"
}
```

**Response (201 Created):**

```json
{
  "id": "uuid-generado",
  "documentTypeId": 1,
  "documentNumber": "12345678",
  "firstName": "Juan",
  "lastName": "Pérez",
  "middleName": "Carlos",
  "fullName": "Juan Carlos Pérez",
  "birthDate": "1990-05-15",
  "age": 34,
  "gender": "M",
  "personalPhone": "+51987654321",
  "workPhone": "+5112345678",
  "personalEmail": "juan.perez@email.com",
  "address": "Av. Principal 123, Lima",
  "createdAt": "2025-01-08T10:00:00"
}
```

---

### 2. Obtener Todas las Personas

**Endpoint:** `GET /api/v1/persons`

**Con Paginación:** `GET /api/v1/persons?page={page}&size={size}`

**Ejemplo:**

```javascript
const getAllPersons = async (page = 0, size = 10) => {
  const token = localStorage.getItem("accessToken");

  const response = await fetch(
    `http://localhost:5002/api/v1/persons?page=${page}&size=${size}`,
    {
      headers: {
        Authorization: `Bearer ${token}`,
      },
    }
  );

  return await response.json();
};
```

---

### 3. Obtener Persona por ID

**Endpoint:** `GET /api/v1/persons/{id}`

**Ejemplo:**

```javascript
const getPersonById = async (personId) => {
  const token = localStorage.getItem("accessToken");

  const response = await fetch(
    `http://localhost:5002/api/v1/persons/${personId}`,
    {
      headers: {
        Authorization: `Bearer ${token}`,
      },
    }
  );

  return await response.json();
};
```

---

### 4. Obtener Persona por Documento

**Endpoint:** `GET /api/v1/persons/document/{documentTypeId}/{documentNumber}`

**Ejemplo:**

```javascript
const getPersonByDocument = async (documentTypeId, documentNumber) => {
  const token = localStorage.getItem("accessToken");

  const response = await fetch(
    `http://localhost:5002/api/v1/persons/document/${documentTypeId}/${documentNumber}`,
    {
      headers: {
        Authorization: `Bearer ${token}`,
      },
    }
  );

  return await response.json();
};
```

---

### 5. Obtener Persona por Email

**Endpoint:** `GET /api/v1/persons/email/{email}`

**Ejemplo:**

```javascript
const getPersonByEmail = async (email) => {
  const token = localStorage.getItem("accessToken");

  const response = await fetch(
    `http://localhost:5002/api/v1/persons/email/${encodeURIComponent(email)}`,
    {
      headers: {
        Authorization: `Bearer ${token}`,
      },
    }
  );

  return await response.json();
};
```

---

### 6. Buscar Personas por Nombre

**Endpoint:** `GET /api/v1/persons/search/name/{name}`

**Ejemplo:**

```javascript
const searchPersonsByName = async (name) => {
  const token = localStorage.getItem("accessToken");

  const response = await fetch(
    `http://localhost:5002/api/v1/persons/search/name/${encodeURIComponent(
      name
    )}`,
    {
      headers: {
        Authorization: `Bearer ${token}`,
      },
    }
  );

  return await response.json();
};
```

---

### 7. Obtener Personas Activas

**Endpoint:** `GET /api/v1/persons/active`

---

### 8. Obtener Personas Inactivas

**Endpoint:** `GET /api/v1/persons/inactive`

---

### 9. Verificar si Existe Documento

**Endpoint:** `GET /api/v1/persons/exists/document/{documentTypeId}/{documentNumber}`

**Response:** `true` o `false`

---

### 10. Verificar si Existe Email

**Endpoint:** `GET /api/v1/persons/exists/email/{email}`

**Response:** `true` o `false`

---

### 11. Actualizar Persona

**Endpoint:** `PUT /api/v1/persons/{id}`

**Request:**

```json
{
  "documentTypeId": 1,
  "documentNumber": "87654321",
  "firstName": "Juan Carlos",
  "lastName": "Pérez García",
  "middleName": "Antonio",
  "birthDate": "1990-05-15",
  "gender": "M",
  "personalPhone": "+51987654321",
  "workPhone": "+5112345678",
  "personalEmail": "juan.perez.updated@email.com",
  "address": "Nueva dirección 456, Lima"
}
```

**Ejemplo:**

```javascript
const updatePerson = async (personId, personData) => {
  const token = localStorage.getItem("accessToken");

  const response = await fetch(
    `http://localhost:5002/api/v1/persons/${personId}`,
    {
      method: "PUT",
      headers: {
        Authorization: `Bearer ${token}`,
        "Content-Type": "application/json",
      },
      body: JSON.stringify(personData),
    }
  );

  return await response.json();
};
```

---

### 12. Eliminar Persona (Lógico)

**Endpoint:** `DELETE /api/v1/persons/{id}`

---

### 13. Restaurar Persona

**Endpoint:** `PATCH /api/v1/persons/{id}/restore`

---

## 🎭 Gestión de Roles

### 1. Crear Rol

**Endpoint:** `POST /api/v1/roles`

**Request:**

```json
{
  "name": "MANAGER",
  "description": "Rol de gerente con permisos de gestión",
  "isSystem": false,
  "active": true
}
```

---

### 2. Obtener Todos los Roles

**Endpoint:** `GET /api/v1/roles`

**Con filtros:** `GET /api/v1/roles?active={true/false}`

**Response:**

```json
[
  {
    "id": "uuid",
    "name": "ADMIN",
    "description": "Administrador del sistema",
    "isSystem": true,
    "active": true,
    "createdAt": "2025-01-08T10:00:00"
  }
]
```

**Ejemplo:**

```javascript
const getAllRoles = async (activeOnly = null) => {
  const token = localStorage.getItem("accessToken");

  let url = "http://localhost:5002/api/v1/roles";
  if (activeOnly !== null) {
    url += `?active=${activeOnly}`;
  }

  const response = await fetch(url, {
    headers: {
      Authorization: `Bearer ${token}`,
    },
  });

  return await response.json();
};
```

---

### 3. Obtener Rol por ID

**Endpoint:** `GET /api/v1/roles/{id}`

**Ejemplo:**

```javascript
const getRoleById = async (roleId) => {
  const token = localStorage.getItem("accessToken");

  const response = await fetch(`http://localhost:5002/api/v1/roles/${roleId}`, {
    headers: {
      Authorization: `Bearer ${token}`,
    },
  });

  return await response.json();
};
```

---

### 4. Obtener Rol por Nombre

**Endpoint:** `GET /api/v1/roles/name/{name}`

**Ejemplo:**

```javascript
const getRoleByName = async (roleName) => {
  const token = localStorage.getItem("accessToken");

  const response = await fetch(
    `http://localhost:5002/api/v1/roles/name/${roleName}`,
    {
      headers: {
        Authorization: `Bearer ${token}`,
      },
    }
  );

  return await response.json();
};
```

---

### 5. Actualizar Rol

**Endpoint:** `PUT /api/v1/roles/{id}`

**Request:**

```json
{
  "name": "MANAGER_UPDATED",
  "description": "Gerente con permisos actualizados",
  "active": true
}
```

**Ejemplo:**

```javascript
const updateRole = async (roleId, roleData) => {
  const token = localStorage.getItem("accessToken");

  const response = await fetch(`http://localhost:5002/api/v1/roles/${roleId}`, {
    method: "PUT",
    headers: {
      Authorization: `Bearer ${token}`,
      "Content-Type": "application/json",
    },
    body: JSON.stringify(roleData),
  });

  return await response.json();
};
```

---

### 6. Eliminar Rol (Lógico)

**Endpoint:** `DELETE /api/v1/roles/{id}`

**Ejemplo:**

```javascript
const deleteRole = async (roleId) => {
  const token = localStorage.getItem("accessToken");

  const response = await fetch(`http://localhost:5002/api/v1/roles/${roleId}`, {
    method: "DELETE",
    headers: {
      Authorization: `Bearer ${token}`,
    },
  });

  return await response.text();
};
```

---

### 7. Restaurar Rol

**Endpoint:** `PATCH /api/v1/roles/{id}/restore`

---

## 🔑 Gestión de Permisos

### 1. Crear Permiso

**Endpoint:** `POST /api/v1/permissions`

**Request:**

```json
{
  "module": "users",
  "action": "write",
  "resource": "profile",
  "description": "Permiso para editar perfiles de usuario"
}
```

---

### 2. Obtener Todos los Permisos

**Endpoint:** `GET /api/v1/permissions`

**Response:**

```json
[
  {
    "id": "uuid",
    "module": "users",
    "action": "write",
    "resource": "*",
    "description": "Permiso para gestionar usuarios",
    "createdAt": "2025-01-08T10:00:00"
  }
]
```

**Ejemplo:**

```javascript
const getAllPermissions = async () => {
  const token = localStorage.getItem("accessToken");

  const response = await fetch("http://localhost:5002/api/v1/permissions", {
    headers: {
      Authorization: `Bearer ${token}`,
    },
  });

  return await response.json();
};
```

---

### 3. Obtener Permiso por ID

**Endpoint:** `GET /api/v1/permissions/{id}`

---

### 4. Buscar Permisos

**Endpoint:** `GET /api/v1/permissions/search?module={module}&action={action}&resource={resource}`

**Parámetros opcionales:**

- `module`: Filtrar por módulo
- `action`: Filtrar por acción
- `resource`: Filtrar por recurso

**Ejemplo:**

```javascript
const searchPermissions = async (filters = {}) => {
  const token = localStorage.getItem("accessToken");

  const params = new URLSearchParams();
  if (filters.module) params.append("module", filters.module);
  if (filters.action) params.append("action", filters.action);
  if (filters.resource) params.append("resource", filters.resource);

  const response = await fetch(
    `http://localhost:5002/api/v1/permissions/search?${params}`,
    {
      headers: {
        Authorization: `Bearer ${token}`,
      },
    }
  );

  return await response.json();
};
```

---

### 5. Actualizar Permiso

**Endpoint:** `PUT /api/v1/permissions/{id}`

**Request:**

```json
{
  "module": "users",
  "action": "write",
  "resource": "profile",
  "description": "Permiso actualizado para editar perfiles"
}
```

---

### 6. Eliminar Permiso (Lógico)

**Endpoint:** `DELETE /api/v1/permissions/{id}`

---

### 7. Restaurar Permiso

**Endpoint:** `PATCH /api/v1/permissions/{id}/restore`

---

## � Tipos deo Documento

### 1. Obtener Todos los Tipos de Documento

**Endpoint:** `GET /api/v1/document-types`

**Response:**

```json
[
  {
    "id": 1,
    "code": "DNI",
    "description": "Documento Nacional de Identidad",
    "length": 8,
    "active": true
  },
  {
    "id": 2,
    "code": "CE",
    "description": "Carné de Extranjería",
    "length": 12,
    "active": true
  },
  {
    "id": 3,
    "code": "PASS",
    "description": "Pasaporte",
    "length": 12,
    "active": true
  }
]
```

**Ejemplo:**

```javascript
const getDocumentTypes = async () => {
  const token = localStorage.getItem("accessToken");

  const response = await fetch("http://localhost:5002/api/v1/document-types", {
    headers: {
      Authorization: `Bearer ${token}`,
    },
  });

  return await response.json();
};
```

---

### 2. Obtener Tipo de Documento por ID

**Endpoint:** `GET /api/v1/document-types/{id}`

**Ejemplo:**

```javascript
const getDocumentTypeById = async (documentTypeId) => {
  const token = localStorage.getItem("accessToken");

  const response = await fetch(
    `http://localhost:5002/api/v1/document-types/${documentTypeId}`,
    {
      headers: {
        Authorization: `Bearer ${token}`,
      },
    }
  );

  return await response.json();
};
```

---

## 🔗 Asignaciones (Usuario-Rol y Rol-Permiso)

### 1. Obtener Roles de un Usuario

**Endpoint:** `GET /api/v1/users/{userId}/roles`

**Response:**

```json
[
  {
    "userId": "uuid",
    "roleId": "uuid",
    "roleName": "ADMIN",
    "assignedBy": "uuid",
    "assignedAt": "2025-01-08T10:00:00",
    "active": true
  }
]
```

---

### 2. Asignar Rol a Usuario

**Endpoint:** `POST /api/v1/users/{userId}/roles/{roleId}`

**Request:**

```json
{
  "assignedBy": "uuid-usuario-asignador",
  "expirationDate": "2025-12-31",
  "active": true
}
```

**Ejemplo:**

```javascript
const assignRoleToUser = async (userId, roleId, assignedBy) => {
  const token = localStorage.getItem("accessToken");

  const response = await fetch(
    `http://localhost:5002/api/v1/users/${userId}/roles/${roleId}`,
    {
      method: "POST",
      headers: {
        Authorization: `Bearer ${token}`,
        "Content-Type": "application/json",
      },
      body: JSON.stringify({
        assignedBy,
        active: true,
      }),
    }
  );

  return await response.json();
};
```

---

### 3. Quitar Rol de Usuario

**Endpoint:** `DELETE /api/v1/users/{userId}/roles/{roleId}`

---

### 4. Quitar Rol de Usuario

**Endpoint:** `DELETE /api/v1/users/{userId}/roles/{roleId}`

**Ejemplo:**

```javascript
const removeRoleFromUser = async (userId, roleId) => {
  const token = localStorage.getItem("accessToken");

  const response = await fetch(
    `http://localhost:5002/api/v1/users/${userId}/roles/${roleId}`,
    {
      method: "DELETE",
      headers: {
        Authorization: `Bearer ${token}`,
      },
    }
  );

  return await response.text();
};
```

---

### 5. Obtener Usuarios con un Rol Específico

**Endpoint:** `GET /api/v1/roles/{roleId}/users`

**Response:**

```json
[
  {
    "userId": "uuid",
    "username": "jperez",
    "roleId": "uuid",
    "roleName": "ADMIN",
    "assignedBy": "uuid",
    "assignedAt": "2025-01-08T10:00:00",
    "active": true
  }
]
```

---

### 6. Obtener Permisos de un Rol

**Endpoint:** `GET /api/v1/roles/{roleId}/permissions`

**Response:**

```json
[
  {
    "roleId": "uuid",
    "roleName": "ADMIN",
    "permissionId": "uuid",
    "module": "users",
    "action": "write",
    "resource": "*",
    "description": "Gestión completa de usuarios"
  }
]
```

**Ejemplo:**

```javascript
const getRolePermissions = async (roleId) => {
  const token = localStorage.getItem("accessToken");

  const response = await fetch(
    `http://localhost:5002/api/v1/roles/${roleId}/permissions`,
    {
      headers: {
        Authorization: `Bearer ${token}`,
      },
    }
  );

  return await response.json();
};
```

---

### 7. Asignar Permiso a Rol

**Endpoint:** `POST /api/v1/roles/{roleId}/permissions/{permissionId}`

**Ejemplo:**

```javascript
const assignPermissionToRole = async (roleId, permissionId) => {
  const token = localStorage.getItem("accessToken");

  const response = await fetch(
    `http://localhost:5002/api/v1/roles/${roleId}/permissions/${permissionId}`,
    {
      method: "POST",
      headers: {
        Authorization: `Bearer ${token}`,
      },
    }
  );

  return await response.json();
};
```

---

### 8. Quitar Permiso de Rol

**Endpoint:** `DELETE /api/v1/roles/{roleId}/permissions/{permissionId}`

---

### 9. Restaurar Permiso a Rol

**Endpoint:** `PATCH /api/v1/roles/{roleId}/permissions/{permissionId}/restore`

---

### 10. Obtener Permisos Efectivos de un Usuario

**Endpoint:** `GET /api/v1/users/{userId}/effective-permissions`

**Response:**

```json
[
  {
    "roleId": "uuid",
    "roleName": "ADMIN",
    "permissionId": "uuid",
    "module": "users",
    "action": "write",
    "resource": "*",
    "description": "Permiso para gestionar usuarios"
  }
]
```

**Ejemplo:**

```javascript
const getUserEffectivePermissions = async (userId) => {
  const token = localStorage.getItem("accessToken");

  const response = await fetch(
    `http://localhost:5002/api/v1/users/${userId}/effective-permissions`,
    {
      headers: {
        Authorization: `Bearer ${token}`,
      },
    }
  );

  return await response.json();
};
```

---

## 🛠️ Utilidades para Frontend

### Cliente API Completo con Axios

```javascript
import axios from "axios";

// Configuración base del cliente API
const api = axios.create({
  baseURL: "http://localhost:5002/api/v1",
  timeout: 10000,
  headers: {
    "Content-Type": "application/json",
  },
});

// Interceptor para agregar token a todas las peticiones
api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem("accessToken");
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => Promise.reject(error)
);

// Interceptor para manejar errores 401 y renovar token automáticamente
api.interceptors.response.use(
  (response) => response,
  async (error) => {
    const originalRequest = error.config;

    if (error.response?.status === 401 && !originalRequest._retry) {
      originalRequest._retry = true;

      try {
        const refreshToken = localStorage.getItem("refreshToken");
        if (!refreshToken) {
          throw new Error("No refresh token available");
        }

        const response = await axios.post(
          "http://localhost:5002/api/v1/auth/refresh",
          { refreshToken }
        );

        const { accessToken } = response.data;
        localStorage.setItem("accessToken", accessToken);

        // Reintentar la petición original con el nuevo token
        originalRequest.headers.Authorization = `Bearer ${accessToken}`;
        return api(originalRequest);
      } catch (refreshError) {
        // Refresh token expirado o inválido, limpiar storage y redirigir
        localStorage.clear();
        window.location.href = "/login";
        return Promise.reject(refreshError);
      }
    }

    return Promise.reject(error);
  }
);

export default api;
```

### Servicio de Autenticación Completo

```javascript
import api from "./api";

class AuthService {
  // Login
  async login(username, password) {
    try {
      const response = await api.post("/auth/login", { username, password });
      const {
        accessToken,
        refreshToken,
        userId,
        username: user,
        roles,
        status,
      } = response.data;

      // Guardar en localStorage
      localStorage.setItem("accessToken", accessToken);
      localStorage.setItem("refreshToken", refreshToken);
      localStorage.setItem(
        "user",
        JSON.stringify({
          userId,
          username: user,
          roles,
          status,
        })
      );

      return response.data;
    } catch (error) {
      throw this.handleError(error);
    }
  }

  // Logout
  async logout() {
    try {
      await api.post("/auth/logout");
    } catch (error) {
      console.warn("Error durante logout:", error);
    } finally {
      localStorage.clear();
    }
  }

  // Verificar si el usuario está autenticado
  isAuthenticated() {
    const token = localStorage.getItem("accessToken");
    const user = localStorage.getItem("user");
    return !!(token && user);
  }

  // Obtener usuario actual
  getCurrentUser() {
    const user = localStorage.getItem("user");
    return user ? JSON.parse(user) : null;
  }

  // Verificar si el usuario tiene un rol específico
  hasRole(role) {
    const user = this.getCurrentUser();
    return user?.roles?.includes(role) || false;
  }

  // Verificar si el usuario tiene alguno de los roles especificados
  hasAnyRole(roles) {
    const user = this.getCurrentUser();
    return roles.some((role) => user?.roles?.includes(role)) || false;
  }

  // Verificar si el token está expirado
  isTokenExpired() {
    const token = localStorage.getItem("accessToken");
    if (!token) return true;

    try {
      const payload = JSON.parse(atob(token.split(".")[1]));
      return payload.exp * 1000 < Date.now();
    } catch {
      return true;
    }
  }

  // Manejar errores de API
  handleError(error) {
    if (error.response) {
      const { status, data } = error.response;

      switch (status) {
        case 400:
          return new Error(data.message || "Datos inválidos");
        case 401:
          return new Error("Credenciales inválidas");
        case 403:
          return new Error("No tienes permisos para realizar esta acción");
        case 423:
          return new Error("Tu cuenta ha sido bloqueada");
        default:
          return new Error(data.message || "Error del servidor");
      }
    }

    return new Error("Error de conexión");
  }
}

export default new AuthService();
```

### Servicio de Usuarios

```javascript
import api from "./api";

class UserService {
  // Crear usuario
  async createUser(userData) {
    const response = await api.post("/users", userData);
    return response.data;
  }

  // Obtener todos los usuarios
  async getAllUsers(page = 0, size = 10) {
    const response = await api.get(`/users?page=${page}&size=${size}`);
    return response.data;
  }

  // Obtener usuario por ID
  async getUserById(userId) {
    const response = await api.get(`/users/${userId}`);
    return response.data;
  }

  // Obtener usuario por username
  async getUserByUsername(username) {
    const response = await api.get(`/users/username/${username}`);
    return response.data;
  }

  // Actualizar usuario
  async updateUser(userId, userData) {
    const response = await api.put(`/users/${userId}`, userData);
    return response.data;
  }

  // Suspender usuario
  async suspendUser(userId, updatedBy) {
    const response = await api.patch(
      `/users/${userId}/suspend?updatedBy=${updatedBy}`
    );
    return response.data;
  }

  // Eliminar usuario
  async deleteUser(userId, updatedBy) {
    const response = await api.delete(
      `/users/${userId}?updatedBy=${updatedBy}`
    );
    return response.data;
  }

  // Obtener roles de un usuario
  async getUserRoles(userId) {
    const response = await api.get(`/users/${userId}/roles`);
    return response.data;
  }

  // Asignar rol a usuario
  async assignRoleToUser(userId, roleId, assignedBy) {
    const response = await api.post(`/users/${userId}/roles/${roleId}`, {
      assignedBy,
      active: true,
    });
    return response.data;
  }

  // Obtener permisos efectivos de un usuario
  async getUserEffectivePermissions(userId) {
    const response = await api.get(`/users/${userId}/effective-permissions`);
    return response.data;
  }
}

export default new UserService();
```

---

### Hook de React para Autenticación

```javascript
import {
  useState,
  useEffect,
  createContext,
  useContext,
  useCallback,
} from "react";
import AuthService from "./AuthService";

const AuthContext = createContext();

export const AuthProvider = ({ children }) => {
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(true);
  const [isAuthenticated, setIsAuthenticated] = useState(false);

  // Verificar autenticación al cargar
  useEffect(() => {
    const checkAuth = () => {
      if (AuthService.isAuthenticated() && !AuthService.isTokenExpired()) {
        const currentUser = AuthService.getCurrentUser();
        setUser(currentUser);
        setIsAuthenticated(true);
      } else {
        setUser(null);
        setIsAuthenticated(false);
        localStorage.clear();
      }
      setLoading(false);
    };

    checkAuth();
  }, []);

  // Login
  const login = useCallback(async (username, password) => {
    try {
      setLoading(true);
      const response = await AuthService.login(username, password);

      const currentUser = AuthService.getCurrentUser();
      setUser(currentUser);
      setIsAuthenticated(true);

      return response;
    } catch (error) {
      setUser(null);
      setIsAuthenticated(false);
      throw error;
    } finally {
      setLoading(false);
    }
  }, []);

  // Logout
  const logout = useCallback(async () => {
    try {
      await AuthService.logout();
    } finally {
      setUser(null);
      setIsAuthenticated(false);
    }
  }, []);

  // Verificar rol
  const hasRole = useCallback((role) => {
    return AuthService.hasRole(role);
  }, []);

  // Verificar múltiples roles
  const hasAnyRole = useCallback((roles) => {
    return AuthService.hasAnyRole(roles);
  }, []);

  // Verificar si es admin
  const isAdmin = useCallback(() => {
    return hasAnyRole(["ADMIN", "SUPER_ADMIN"]);
  }, [hasAnyRole]);

  // Verificar si es super admin
  const isSuperAdmin = useCallback(() => {
    return hasRole("SUPER_ADMIN");
  }, [hasRole]);

  const value = {
    user,
    loading,
    isAuthenticated,
    login,
    logout,
    hasRole,
    hasAnyRole,
    isAdmin,
    isSuperAdmin,
  };

  return <AuthContext.Provider value={value}>ren}</AuthContext.Provider>;
};

export const useAuth = () => {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error("useAuth debe usarse dentro de AuthProvider");
  }
  return context;
};
```

### Hook para Gestión de Usuarios

```javascript
import { useState, useCallback } from "react";
import UserService from "./UserService";

export const useUsers = () => {
  const [users, setUsers] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);

  // Cargar usuarios
  const loadUsers = useCallback(async (page = 0, size = 10) => {
    try {
      setLoading(true);
      setError(null);
      const data = await UserService.getAllUsers(page, size);
      setUsers(data);
      return data;
    } catch (err) {
      setError(err.message);
      throw err;
    } finally {
      setLoading(false);
    }
  }, []);

  // Crear usuario
  const createUser = useCallback(async (userData) => {
    try {
      setLoading(true);
      setError(null);
      const newUser = await UserService.createUser(userData);
      setUsers((prev) => [...prev, newUser]);
      return newUser;
    } catch (err) {
      setError(err.message);
      throw err;
    } finally {
      setLoading(false);
    }
  }, []);

  // Actualizar usuario
  const updateUser = useCallback(async (userId, userData) => {
    try {
      setLoading(true);
      setError(null);
      const updatedUser = await UserService.updateUser(userId, userData);
      setUsers((prev) =>
        prev.map((user) => (user.id === userId ? updatedUser : user))
      );
      return updatedUser;
    } catch (err) {
      setError(err.message);
      throw err;
    } finally {
      setLoading(false);
    }
  }, []);

  // Eliminar usuario
  const deleteUser = useCallback(async (userId, updatedBy) => {
    try {
      setLoading(true);
      setError(null);
      await UserService.deleteUser(userId, updatedBy);
      setUsers((prev) => prev.filter((user) => user.id !== userId));
    } catch (err) {
      setError(err.message);
      throw err;
    } finally {
      setLoading(false);
    }
  }, []);

  return {
    users,
    loading,
    error,
    loadUsers,
    createUser,
    updateUser,
    deleteUser,
  };
};
```

---

### Componente de Ruta Protegida (React)

```javascript
import { Navigate } from "react-router-dom";
import { useAuth } from "./AuthContext";

const ProtectedRoute = ({ children, roles = [] }) => {
  const { user, loading, hasAnyRole } = useAuth();

  if (loading) {
    return <div>Cargando...</div>;
  }

  if (!user) {
    return <Navigate to="/login" replace />;
  }

  if (roles.length > 0 && !hasAnyRole(roles)) {
    return <Navigate to="/unauthorized" replace />;
  }

  return children;
};

export default ProtectedRoute;
```

**Uso:**

```javascript
<Route
  path="/admin"
  element={
    <ProtectedRoute roles={["ADMIN", "SUPER_ADMIN"]}>
      <AdminPanel />
    </ProtectedRoute>
  }
/>
```

---

## 📊 Códigos de Estado HTTP

| Código | Descripción                                  |
| ------ | -------------------------------------------- |
| 200    | OK - Petición exitosa                        |
| 201    | Created - Recurso creado exitosamente        |
| 204    | No Content - Operación exitosa sin contenido |
| 400    | Bad Request - Datos inválidos                |
| 401    | Unauthorized - Token inválido o expirado     |
| 403    | Forbidden - Sin permisos para el recurso     |
| 404    | Not Found - Recurso no encontrado            |
| 409    | Conflict - Recurso duplicado                 |
| 423    | Locked - Usuario bloqueado                   |
| 500    | Internal Server Error - Error del servidor   |

---

## ⚠️ Manejo de Errores

### Estructura de Error

```json
{
  "timestamp": "2025-01-08T10:00:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Descripción del error",
  "path": "/api/v1/users"
}
```

### Ejemplo de Manejo de Errores

```javascript
const handleApiError = (error) => {
  if (error.response) {
    // Error de respuesta del servidor
    const { status, data } = error.response;

    switch (status) {
      case 400:
        console.error("Datos inválidos:", data.message);
        break;
      case 401:
        console.error("No autorizado, redirigiendo a login...");
        window.location.href = "/login";
        break;
      case 403:
        console.error("Sin permisos:", data.message);
        break;
      case 404:
        console.error("Recurso no encontrado:", data.message);
        break;
      case 409:
        console.error("Conflicto:", data.message);
        break;
      case 423:
        console.error("Usuario bloqueado:", data.message);
        break;
      default:
        console.error("Error del servidor:", data.message);
    }
  } else if (error.request) {
    // Error de red
    console.error("Error de conexión con el servidor");
  } else {
    console.error("Error:", error.message);
  }
};
```

---

## 🔒 Seguridad y Mejores Prácticas

### 1. Almacenamiento de Tokens

```javascript
// ✅ CORRECTO - Usar localStorage para SPAs
localStorage.setItem("accessToken", token);

// ❌ EVITAR - No almacenar en cookies sin httpOnly
document.cookie = `token=${token}`;
```

### 2. Renovación Automática de Tokens

```javascript
// Renovar token 5 minutos antes de que expire
const scheduleTokenRefresh = (expiresIn) => {
  const refreshTime = (expiresIn - 300) * 1000; // 5 min antes

  setTimeout(async () => {
    try {
      await refreshAccessToken();
    } catch (error) {
      console.error("Error al renovar token:", error);
      window.location.href = "/login";
    }
  }, refreshTime);
};
```

### 3. Validación de Permisos en Frontend

```javascript
const canEditUser = (user, targetUserId) => {
  // Validar en frontend, pero SIEMPRE validar en backend
  if (user.roles.includes("SUPER_ADMIN")) return true;
  if (user.roles.includes("ADMIN")) return true;
  if (user.userId === targetUserId) return true; // Editar propio perfil
  return false;
};
```

### 4. Timeout de Sesión por Inactividad

```javascript
let inactivityTimer;

const resetInactivityTimer = () => {
  clearTimeout(inactivityTimer);

  inactivityTimer = setTimeout(() => {
    alert("Sesión expirada por inactividad");
    logout();
  }, 30 * 60 * 1000); // 30 minutos
};

// Escuchar eventos de actividad
document.addEventListener("mousemove", resetInactivityTimer);
document.addEventListener("keypress", resetInactivityTimer);
```

---

## 📚 Documentación Adicional

### Swagger UI

Accede a la documentación interactiva en:

```
http://localhost:5002/webjars/swagger-ui/index.html
```

### OpenAPI Specification

```
http://localhost:5002/api-docs
```

---

## 🐛 Troubleshooting

### Error: CORS

Si recibes errores de CORS, verifica que el backend tenga configurado:

```yaml
# application.yml
spring:
  webflux:
    cors:
      allowed-origins: "http://localhost:3000"
      allowed-methods: "*"
      allowed-headers: "*"
```

### Error: Token Expirado

```javascript
// Verificar si el token está expirado antes de hacer peticiones
const isTokenExpired = () => {
  const token = localStorage.getItem("accessToken");
  if (!token) return true;

  try {
    const payload = JSON.parse(atob(token.split(".")[1]));
    return payload.exp * 1000 < Date.now();
  } catch {
    return true;
  }
};
```

### Error: Usuario Bloqueado (423)

```javascript
if (error.response?.status === 423) {
  alert("Tu cuenta ha sido bloqueada. Contacta al administrador.");
  logout();
}
```

---

## 📞 Soporte

## 📊 Ejemplos de Uso Completos

### Formulario de Login (React)

```javascript
import React, { useState } from "react";
import { useAuth } from "./AuthContext";
import { useNavigate } from "react-router-dom";

const LoginForm = () => {
  const [credentials, setCredentials] = useState({
    username: "",
    password: "",
  });
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const { login } = useAuth();
  const navigate = useNavigate();

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);
    setError("");

    try {
      await login(credentials.username, credentials.password);
      navigate("/dashboard");
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  return (
    <form onSubmit={handleSubmit}>
      <div>
        <label>Usuario:</label>
        <input
          type="text"
          value={credentials.username}
          onChange={(e) =>
            setCredentials((prev) => ({
              ...prev,
              username: e.target.value,
            }))
          }
          required
        />
      </div>

      <div>
        <label>Contraseña:</label>
        <input
          type="password"
          value={credentials.password}
          onChange={(e) =>
            setCredentials((prev) => ({
              ...prev,
              password: e.target.value,
            }))
          }
          required
        />
      </div>

      {error && <div className="error">{error}</div>}

      <button type="submit" disabled={loading}>
        {loading ? "Iniciando sesión..." : "Iniciar Sesión"}
      </button>
    </form>
  );
};

export default LoginForm;
```

### Lista de Usuarios con Paginación

```javascript
import React, { useEffect, useState } from "react";
import { useUsers } from "./useUsers";
import { useAuth } from "./AuthContext";

const UsersList = () => {
  const { users, loading, error, loadUsers, deleteUser } = useUsers();
  const { hasAnyRole } = useAuth();
  const [page, setPage] = useState(0);
  const [size] = useState(10);

  useEffect(() => {
    loadUsers(page, size);
  }, [loadUsers, page, size]);

  const handleDelete = async (userId) => {
    if (window.confirm("¿Estás seguro de eliminar este usuario?")) {
      try {
        const currentUser = JSON.parse(localStorage.getItem("user"));
        await deleteUser(userId, currentUser.userId);
      } catch (err) {
        alert("Error al eliminar usuario: " + err.message);
      }
    }
  };

  if (loading) return <div>Cargando usuarios...</div>;
  if (error) return <div>Error: {error}</div>;

  return (
    <div>
      <h2>Gestión de Usuarios</h2>

      <table>
        <thead>
          <tr>
            <th>Username</th>
            <th>Estado</th>
            <th>Último Login</th>
            {hasAnyRole(["ADMIN", "SUPER_ADMIN"]) && <th>Acciones</th>}
          </tr>
        </thead>
        <tbody>
          {users.map((user) => (
            <tr key={user.id}>
              <td>{user.username}</td>
              <td>{user.status}</td>
              <td>{user.lastLogin || "Nunca"}</td>
              {hasAnyRole(["ADMIN", "SUPER_ADMIN"]) && (
                <td>
                  <button onClick={() => handleDelete(user.id)}>
                    Eliminar
                  </button>
                </td>
              )}
            </tr>
          ))}
        </tbody>
      </table>

      <div>
        <button
          onClick={() => setPage((p) => Math.max(0, p - 1))}
          disabled={page === 0}
        >
          Anterior
        </button>
        <span>Página {page + 1}</span>
        <button onClick={() => setPage((p) => p + 1)}>Siguiente</button>
      </div>
    </div>
  );
};

export default UsersList;
```

---

## 📞 Soporte

Para más información, consulta la documentación completa del backend o la documentación Swagger en:

**Swagger UI:** `http://localhost:5002/swagger-ui.html`  
**OpenAPI Docs:** `http://localhost:5002/api-docs`

---

## 📝 Changelog

- ✅ API REST completa con 50+ endpoints
- ✅ Autenticación JWT con refresh tokens automático
- ✅ Gestión completa de usuarios, personas, roles y permisos
- ✅ Sistema de asignaciones usuario-rol y rol-permiso
- ✅ Tipos de documento configurables
- ✅ Documentación Swagger integrada
- ✅ CORS configurado para desarrollo
- ✅ Ejemplos completos para React y JavaScript vanilla
- ✅ Servicios y hooks reutilizables
- ✅ Manejo automático de errores y renovación de tokens

---

**🎉 ¡Listo para integrar con tu frontend!**

---

**🎉 ¡Documentación completa para integrar con tu frontend!**

Esta documentación incluye todos los endpoints disponibles, ejemplos de código, servicios reutilizables y mejores prácticas para una integración exitosa con cualquier framework de frontend.
