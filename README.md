# 🔐 Authentication Service

> Microservicio empresarial de autenticación y autorización con arquitectura reactiva

[![Java](https://img.shields.io/badge/Java-17-orange.svg)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.6-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-15+-blue.svg)](https://www.postgresql.org/)
[![License](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

Sistema completo de gestión de usuarios, roles y permisos con **Spring Boot WebFlux**, **R2DBC**, **JWT** y **PostgreSQL**. Implementa autenticación segura, control de acceso basado en roles (RBAC) y arquitectura reactiva para alta concurrencia.

---

## 📋 Tabla de Contenidos

- [Características](#-características-principales)
- [Tecnologías](#-stack-tecnológico)
- [Arquitectura](#-arquitectura)
- [Modelo de Datos](#-modelo-de-datos)
- [Endpoints API](#-endpoints-api)
- [Instalación](#-instalación-y-configuración)
- [Configuración](#-configuración)
- [Uso y Ejemplos](#-uso-y-ejemplos)
- [Seguridad](#-seguridad)
- [Documentación](#-documentación-api)
- [Troubleshooting](#-troubleshooting)
- [Contribución](#-contribución)

---

## ✨ Características Principales

### 🔐 Autenticación y Seguridad

- **JWT Authentication** - Tokens de acceso y renovación con expiración configurable
- **Spring Security WebFlux** - Seguridad reactiva completa
- **BCrypt Password Encoding** - Encriptación robusta con salt automático
- **Rate Limiting** - Protección contra ataques DDoS y fuerza bruta
- **CORS Configurado** - Integración segura con frontend
- **Bloqueo Automático** - Protección tras múltiples intentos fallidos
- **Token Validation** - Endpoint para validar tokens JWT

### 👥 Gestión de Usuarios

- **CRUD Completo** - Crear, leer, actualizar, eliminar (soft delete)
- **Estados de Usuario** - ACTIVE, INACTIVE, SUSPENDED
- **Búsquedas Avanzadas** - Por username, documento, email, área, posición
- **Filtros Múltiples** - Por status, área, posición, manager
- **Validaciones Exhaustivas** - Bean Validation + personalizadas
- **Auditoría Automática** - Registro de cambios con created_by/updated_by
- **Gestión de Bloqueos** - Bloqueo/desbloqueo temporal de usuarios
- **Jerarquía Organizacional** - Soporte para managers y estructura de reportes

### 🎭 Sistema RBAC (Role-Based Access Control)

- **Roles Jerárquicos** - SUPER_ADMIN, ADMIN, USER_MANAGER, VIEWER
- **Permisos Granulares** - Por módulo (users, persons, roles, permissions, assignments)
- **Acciones Específicas** - read, write, delete, manage
- **Asignación Flexible** - Usuario-Rol con expiración opcional
- **Roles del Sistema** - Roles protegidos no modificables (is_system)
- **Permisos Efectivos** - Cálculo automático por usuario
- **Multi-tenancy** - Soporte para múltiples municipalidades (municipal_code)

### 🛠️ Características Técnicas

- **Arquitectura Reactiva** - WebFlux + R2DBC para alta concurrencia
- **Base de Datos PostgreSQL** - Esquema robusto con constraints y foreign keys
- **Documentación Swagger** - API interactiva en `/swagger-ui.html`
- **Logging Avanzado** - Rotación automática de logs con SLF4J + Logback
- **Monitoreo** - Spring Boot Actuator con endpoints de health y metrics
- **Configuración Flexible** - Variables de entorno y profiles
- **Versionado Optimista** - Control de concurrencia con campo version
- **Pool de Conexiones** - R2DBC connection pool optimizado

---

## 🚀 Stack Tecnológico

### Backend Framework

| Tecnología            | Versión | Descripción               |
| --------------------- | ------- | ------------------------- |
| **Java**              | 17 LTS  | Lenguaje de programación  |
| **Spring Boot**       | 3.5.6   | Framework empresarial     |
| **Spring WebFlux**    | 6.x     | Programación reactiva     |
| **Spring Data R2DBC** | 3.x     | Acceso reactivo a BD      |
| **Spring Security**   | 6.x     | Seguridad y autenticación |

### Seguridad

| Tecnología | Versión | Descripción                 |
| ---------- | ------- | --------------------------- |
| **JJWT**   | 0.12.3  | JSON Web Tokens             |
| **BCrypt** | -       | Encriptación de contraseñas |

### Base de Datos

| Tecnología           | Versión | Descripción              |
| -------------------- | ------- | ------------------------ |
| **PostgreSQL**       | 15+     | Base de datos relacional |
| **R2DBC PostgreSQL** | 1.x     | Driver reactivo          |

### Documentación y Validación

| Tecnología             | Versión | Descripción               |
| ---------------------- | ------- | ------------------------- |
| **SpringDoc OpenAPI**  | 2.7.0   | Documentación Swagger     |
| **Jakarta Validation** | 3.x     | Validaciones declarativas |
| **Lombok**             | 1.18.x  | Reducción de boilerplate  |

### Herramientas

| Tecnología          | Versión | Descripción             |
| ------------------- | ------- | ----------------------- |
| **Maven**           | 3.9+    | Gestión de dependencias |
| **SLF4J + Logback** | 2.x     | Sistema de logging      |
| **Jackson**         | 2.x     | Serialización JSON      |

---

## 🏗️ Arquitectura

### Arquitectura en Capas

```
┌─────────────────────────────────────────────────────────────┐
│                    CAPA DE PRESENTACIÓN                      │
│  ┌────────────────────────────────────────────────────┐     │
│  │  Controllers (REST API)                            │     │
│  │  - AuthController                                  │     │
│  │  - UserController                                  │     │
│  │  - PersonController                                │     │
│  │  - RoleController                                  │     │
│  │  - PermissionController                            │     │
│  │  - AssignmentController                            │     │
│  └────────────────────────────────────────────────────┘     │
│                                                               │
│  ┌────────────────────────────────────────────────────┐     │
│  │  Security Filters                                  │     │
│  │  - JwtAuthenticationFilter                         │     │
│  │  - RateLimitFilter                                 │     │
│  │  - CorsFilter                                      │     │
│  └────────────────────────────────────────────────────┘     │
└───────────────────────────┬───────────────────────────────────┘
                            │ DTOs
                            ▼
┌─────────────────────────────────────────────────────────────┐
│                    CAPA DE LÓGICA DE NEGOCIO                 │
│  ┌────────────────────────────────────────────────────┐     │
│  │  Services (Interfaces + Implementaciones)          │     │
│  │  - AuthService / AuthServiceImpl                   │     │
│  │  - UserService / UserServiceImpl                   │     │
│  │  - PersonService / PersonServiceImpl               │     │
│  │  - RoleService / RoleServiceImpl                   │     │
│  │  - PermissionService / PermissionServiceImpl       │     │
│  │  - AssignmentService / AssignmentServiceImpl       │     │
│  │  - JwtService / JwtServiceImpl                     │     │
│  └────────────────────────────────────────────────────┘     │
└───────────────────────────┬───────────────────────────────────┘
                            │ Entities
                            ▼
┌─────────────────────────────────────────────────────────────┐
│                    CAPA DE PERSISTENCIA                       │
│  ┌────────────────────────────────────────────────────┐     │
│  │  Repositories (Spring Data R2DBC)                  │     │
│  │  - UserRepository                                  │     │
│  │  - PersonRepository                                │     │
│  │  - RoleRepository                                  │     │
│  │  - PermissionRepository                            │     │
│  │  - UserRoleRepository                              │     │
│  │  - RolePermissionRepository                        │     │
│  └────────────────────────────────────────────────────┘     │
└───────────────────────────┬───────────────────────────────────┘
                            │ SQL Queries
                            ▼
┌─────────────────────────────────────────────────────────────┐
│                    BASE DE DATOS                              │
│                    PostgreSQL 15+                             │
└─────────────────────────────────────────────────────────────┘
```

### Estructura del Proyecto

```
src/main/java/edu/pe/vallegrande/AuthenticationService/
├── config/                    # Configuraciones
│   ├── AuditConfig.java       # Configuración de auditoría
│   ├── CorsConfig.java        # Configuración CORS
│   ├── R2dbcConfig.java       # Configuración R2DBC
│   ├── RateLimitConfig.java   # Configuración rate limiting
│   ├── SecurityConfig.java    # Configuración de seguridad
│   ├── SwaggerConfig.java     # Configuración Swagger/OpenAPI
│   └── WebFluxConfig.java     # Configuración WebFlux
├── controller/                # Controladores REST
│   ├── AssignmentController.java
│   ├── AuthController.java
│   ├── PermissionController.java
│   ├── PersonController.java
│   ├── RoleController.java
│   └── UserController.java
├── dto/                       # Data Transfer Objects
│   ├── validation/            # Validaciones personalizadas
│   │   ├── MinimumAge.java
│   │   ├── MinimumAgeValidator.java
│   │   └── ValidationUtils.java
│   ├── AssignRoleRequestDto.java
│   ├── ErrorResponseDto.java
│   ├── LoginRequestDto.java
│   ├── LoginResponseDto.java
│   ├── PageResponseDto.java
│   ├── PermissionRequestDto.java
│   ├── PermissionResponseDto.java
│   ├── PersonRequestDto.java
│   ├── PersonResponseDto.java
│   ├── RefreshTokenRequestDto.java
│   ├── RolePermissionAssignmentDto.java
│   ├── RoleRequestDto.java
│   ├── RoleResponseDto.java
│   ├── TokenResponseDto.java
│   ├── UserRequestDto.java
│   ├── UserResponseDto.java
│   └── UserRoleAssignmentDto.java
├── exception/                 # Manejo de excepciones
│   ├── DuplicateResourceException.java
│   ├── GlobalExceptionHandler.java
│   └── ResourceNotFoundException.java
├── model/                     # Entidades de dominio
│   ├── Permission.java
│   ├── Person.java
│   ├── Role.java
│   ├── RolePermission.java
│   ├── User.java
│   └── UserRole.java
├── repository/                # Acceso a datos
│   ├── PermissionRepository.java
│   ├── PersonRepository.java
│   ├── RolePermissionRepository.java
│   ├── RoleRepository.java
│   ├── UserRepository.java
│   └── UserRoleRepository.java
├── security/                  # Seguridad
│   ├── JwtAuthenticationFilter.java
│   ├── RateLimitFilter.java
│   ├── SecurityConfig.java
│   └── SecurityUtils.java
├── service/                   # Lógica de negocio
│   ├── impl/                  # Implementaciones
│   │   ├── AssignmentServiceImpl.java
│   │   ├── AuthServiceImpl.java
│   │   ├── JwtServiceImpl.java
│   │   ├── PermissionServiceImpl.java
│   │   ├── PersonServiceImpl.java
│   │   ├── RoleServiceImpl.java
│   │   └── UserServiceImpl.java
│   ├── AssignmentService.java
│   ├── AuthService.java
│   ├── JwtService.java
│   ├── PermissionService.java
│   ├── PersonService.java
│   ├── RoleService.java
│   └── UserService.java
├── util/                      # Utilidades
│   └── SecurityUtils.java
└── AuthenticationServiceApplication.java

src/main/resources/
├── Database/
│   ├── schema.sql             # Esquema de base de datos
│   └── data.sql               # Datos iniciales
├── META-INF/
│   └── additional-spring-configuration-metadata.json
└── application.yml            # Configuración de la aplicación
```

---

## 📊 Modelo de Datos

### Diagrama Entidad-Relación

```
┌──────────────────┐
│     persons      │
│  ──────────────  │
│  PK id           │
│  FK document_type│◄─── (Referencia externa a microservicio)
│     doc_number   │
│     person_type  │
│     first_name   │
│     last_name    │
│     middle_name  │
│     birth_date   │
│     gender       │
│     personal_email│
│     personal_phone│
│     work_phone   │
│     address      │
│     municipal_code│
│     status       │
└────────┬─────────┘
         │
         │ 1:1
         ▼
┌──────────────────┐       ┌──────────────────┐       ┌──────────────────┐
│      users       │       │   users_roles    │       │      roles       │
│  ──────────────  │──────►│  ──────────────  │──────►│  ──────────────  │
│  PK id           │  N:M  │  PK user_id      │  N:M  │  PK id           │
│  FK person_id    │       │  PK role_id      │       │     name         │
│     username     │       │  FK assigned_by  │       │     description  │
│     password_hash│       │     assigned_at  │       │     is_system    │
│     area_id      │       │     expiration   │       │     active       │
│     position_id  │       │     active       │       │     municipal_code│
│  FK manager_id   │       │     municipal_code│      └────────┬─────────┘
│     municipal_code│      └──────────────────┘               │
│     status       │                                           │ N:M
│     last_login   │                                           ▼
│     login_attempts│                                  ┌──────────────────┐
│     blocked_until│                                   │roles_permissions │
│     preferences  │                                   │  ──────────────  │
│  FK created_by   │                                   │  PK role_id      │
│  FK updated_by   │                                   │  PK permission_id│
│     created_at   │                                   │     status       │
│     updated_at   │                                   │     municipal_code│
│     version      │                                   └────────┬─────────┘
└──────────────────┘                                            │
                                                                │ N:1
                                                                ▼
                                                       ┌──────────────────┐
                                                       │   permissions    │
                                                       │  ──────────────  │
                                                       │  PK id           │
                                                       │     module       │
                                                       │     action       │
                                                       │     resource     │
                                                       │     description  │
                                                       │     status       │
                                                       │     municipal_code│
                                                       │     created_at   │
                                                       └──────────────────┘
```

### Tablas Principales

#### 📋 users

Almacena las credenciales y estado de los usuarios del sistema.

| Campo               | Tipo         | Descripción                         |
| ------------------- | ------------ | ----------------------------------- |
| `id`                | UUID         | Identificador único (PK)            |
| `username`          | VARCHAR(50)  | Nombre de usuario único             |
| `password_hash`     | VARCHAR(500) | Contraseña encriptada (BCrypt)      |
| `person_id`         | UUID         | Referencia a persona (FK)           |
| `area_id`           | UUID         | Área organizacional (opcional)      |
| `position_id`       | UUID         | Posición/cargo (opcional)           |
| `direct_manager_id` | UUID         | Manager directo (FK a users)        |
| `municipal_code`    | UUID         | Código de municipalidad             |
| `status`            | VARCHAR(20)  | Estado: ACTIVE, INACTIVE, SUSPENDED |
| `last_login`        | TIMESTAMP    | Última fecha de inicio de sesión    |
| `login_attempts`    | INTEGER      | Contador de intentos fallidos       |
| `blocked_until`     | TIMESTAMP    | Fecha de desbloqueo automático      |
| `preferences`       | TEXT         | Preferencias del usuario (JSON)     |
| `created_by`        | UUID         | Usuario que creó el registro        |
| `created_at`        | TIMESTAMP    | Fecha de creación                   |
| `updated_by`        | UUID         | Usuario que actualizó el registro   |
| `updated_at`        | TIMESTAMP    | Fecha de última actualización       |
| `version`           | INTEGER      | Control de concurrencia optimista   |

#### 👤 persons

Información personal de los usuarios.

| Campo              | Tipo         | Descripción                     |
| ------------------ | ------------ | ------------------------------- |
| `id`               | UUID         | Identificador único (PK)        |
| `document_type_id` | INTEGER      | Tipo de documento (FK externa)  |
| `document_number`  | VARCHAR(20)  | Número de documento único       |
| `person_type`      | CHAR(1)      | Tipo: N (Natural), J (Jurídica) |
| `first_name`       | VARCHAR(100) | Primer nombre                   |
| `last_name`        | VARCHAR(100) | Apellidos                       |
| `middle_name`      | VARCHAR(100) | Segundo nombre (opcional)       |
| `birth_date`       | DATE         | Fecha de nacimiento             |
| `gender`           | CHAR(1)      | Género: M, F                    |
| `personal_email`   | VARCHAR(200) | Email personal                  |
| `personal_phone`   | VARCHAR(20)  | Teléfono personal               |
| `work_phone`       | VARCHAR(20)  | Teléfono laboral                |
| `address`          | TEXT         | Dirección                       |
| `municipal_code`   | UUID         | Código de municipalidad         |
| `status`           | BOOLEAN      | Estado activo/inactivo          |
| `created_at`       | TIMESTAMP    | Fecha de creación               |
| `updated_at`       | TIMESTAMP    | Fecha de actualización          |

#### 🎭 roles

Definición de roles del sistema.

| Campo            | Tipo        | Descripción                            |
| ---------------- | ----------- | -------------------------------------- |
| `id`             | UUID        | Identificador único (PK)               |
| `name`           | VARCHAR(50) | Nombre del rol único                   |
| `description`    | TEXT        | Descripción del rol                    |
| `is_system`      | BOOLEAN     | Si es rol del sistema (no modificable) |
| `active`         | BOOLEAN     | Si el rol está activo                  |
| `created_by`     | UUID        | Usuario que creó el rol                |
| `municipal_code` | UUID        | Código de municipalidad                |
| `created_at`     | TIMESTAMP   | Fecha de creación                      |

**Roles del Sistema:**

- `SUPER_ADMIN` - Acceso total a todas las funcionalidades
- `ADMIN` - Gestiona usuarios, roles y personas
- `USER_MANAGER` - Gestiona usuarios sin acceso a configuraciones
- `VIEWER` - Acceso solo de lectura

#### 🔑 permissions

Permisos granulares del sistema.

| Campo            | Tipo         | Descripción                         |
| ---------------- | ------------ | ----------------------------------- |
| `id`             | UUID         | Identificador único (PK)            |
| `module`         | VARCHAR(50)  | Módulo del sistema                  |
| `action`         | VARCHAR(50)  | Acción: read, write, delete, manage |
| `resource`       | VARCHAR(100) | Recurso específico (opcional)       |
| `description`    | TEXT         | Descripción del permiso             |
| `status`         | BOOLEAN      | Estado activo/inactivo              |
| `created_by`     | UUID         | Usuario que creó el permiso         |
| `municipal_code` | UUID         | Código de municipalidad             |
| `created_at`     | TIMESTAMP    | Fecha de creación                   |

**Módulos del Sistema:**

- `users` - Gestión de usuarios
- `persons` - Gestión de personas
- `roles` - Gestión de roles
- `permissions` - Gestión de permisos
- `assignments` - Gestión de asignaciones

**Acciones Disponibles:**

- `read` - Lectura de datos
- `write` - Creación y edición
- `delete` - Eliminación
- `manage` - Gestión avanzada

#### 🔗 users_roles

Asignación de roles a usuarios.

| Campo             | Tipo      | Descripción                    |
| ----------------- | --------- | ------------------------------ |
| `user_id`         | UUID      | ID del usuario (PK, FK)        |
| `role_id`         | UUID      | ID del rol (PK, FK)            |
| `assigned_by`     | UUID      | Usuario que asignó el rol      |
| `assigned_at`     | TIMESTAMP | Fecha de asignación            |
| `expiration_date` | DATE      | Fecha de expiración (opcional) |
| `active`          | BOOLEAN   | Si la asignación está activa   |
| `municipal_code`  | UUID      | Código de municipalidad        |

#### 🔗 roles_permissions

Asignación de permisos a roles.

| Campo            | Tipo      | Descripción             |
| ---------------- | --------- | ----------------------- |
| `role_id`        | UUID      | ID del rol (PK, FK)     |
| `permission_id`  | UUID      | ID del permiso (PK, FK) |
| `status`         | BOOLEAN   | Estado activo/inactivo  |
| `municipal_code` | UUID      | Código de municipalidad |
| `created_at`     | TIMESTAMP | Fecha de asignación     |

### 🔑 Campo Municipal Code

El campo `municipal_code` (UUID) está presente en todas las tablas y permite:

- **Multi-tenancy**: Soporte para múltiples municipalidades en la misma base de datos
- **Aislamiento de datos**: Cada municipalidad solo accede a sus propios datos
- **Escalabilidad**: Facilita la expansión a múltiples organizaciones
- **Seguridad**: Previene acceso cruzado entre municipalidades

---

## 🌐 Endpoints API

### 🔐 Autenticación

| Método | Endpoint                | Descripción          | Auth      |
| ------ | ----------------------- | -------------------- | --------- |
| `POST` | `/api/v1/auth/login`    | Iniciar sesión       | Público   |
| `POST` | `/api/v1/auth/logout`   | Cerrar sesión        | Requerido |
| `POST` | `/api/v1/auth/refresh`  | Renovar access token | Público   |
| `POST` | `/api/v1/auth/validate` | Validar token JWT    | Requerido |

### 👤 Usuarios

| Método   | Endpoint                            | Descripción               | Roles                       |
| -------- | ----------------------------------- | ------------------------- | --------------------------- |
| `GET`    | `/api/v1/users`                     | Listar usuarios           | ADMIN, USER_MANAGER, VIEWER |
| `GET`    | `/api/v1/users/{id}`                | Obtener usuario por ID    | ADMIN, USER_MANAGER, VIEWER |
| `GET`    | `/api/v1/users/username/{username}` | Buscar por username       | ADMIN, USER_MANAGER         |
| `GET`    | `/api/v1/users/exists/{username}`   | Verificar existencia      | ADMIN                       |
| `POST`   | `/api/v1/users`                     | Crear usuario             | SUPER_ADMIN, ADMIN          |
| `PUT`    | `/api/v1/users/{id}`                | Actualizar usuario        | SUPER_ADMIN, ADMIN          |
| `DELETE` | `/api/v1/users/{id}`                | Eliminar usuario (lógico) | SUPER_ADMIN                 |
| `PATCH`  | `/api/v1/users/{id}/restore`        | Restaurar usuario         | SUPER_ADMIN                 |
| `PATCH`  | `/api/v1/users/{id}/suspend`        | Suspender usuario         | SUPER_ADMIN, ADMIN          |
| `PATCH`  | `/api/v1/users/{id}/block`          | Bloquear usuario          | SUPER_ADMIN, ADMIN          |
| `PATCH`  | `/api/v1/users/{id}/unblock`        | Desbloquear usuario       | SUPER_ADMIN, ADMIN          |

**Parámetros de Filtro para GET /api/v1/users:**

- `status` - Filtrar por estado (ACTIVE, INACTIVE, SUSPENDED)
- `areaId` - Filtrar por área organizacional
- `positionId` - Filtrar por posición/cargo
- `managerId` - Filtrar por manager directo
- `page` - Número de página (paginación)
- `size` - Tamaño de página (paginación)

### 👥 Personas

| Método   | Endpoint                                     | Descripción               | Roles                            |
| -------- | -------------------------------------------- | ------------------------- | -------------------------------- |
| `GET`    | `/api/v1/persons`                            | Listar personas           | ADMIN, USER_MANAGER, VIEWER      |
| `GET`    | `/api/v1/persons/{id}`                       | Obtener persona por ID    | ADMIN, USER_MANAGER, VIEWER      |
| `GET`    | `/api/v1/persons/document/{typeId}/{number}` | Buscar por documento      | ADMIN, USER_MANAGER              |
| `GET`    | `/api/v1/persons/email/{email}`              | Buscar por email          | ADMIN, USER_MANAGER              |
| `GET`    | `/api/v1/persons/search/name/{name}`         | Buscar por nombre         | ADMIN, USER_MANAGER              |
| `GET`    | `/api/v1/persons/active`                     | Listar activas            | ADMIN, USER_MANAGER              |
| `GET`    | `/api/v1/persons/inactive`                   | Listar inactivas          | ADMIN                            |
| `POST`   | `/api/v1/persons`                            | Crear persona             | SUPER_ADMIN, ADMIN, USER_MANAGER |
| `PUT`    | `/api/v1/persons/{id}`                       | Actualizar persona        | SUPER_ADMIN, ADMIN, USER_MANAGER |
| `DELETE` | `/api/v1/persons/{id}`                       | Eliminar persona (lógico) | SUPER_ADMIN, ADMIN               |
| `PATCH`  | `/api/v1/persons/{id}/restore`               | Restaurar persona         | SUPER_ADMIN, ADMIN               |

### 🎭 Roles

| Método   | Endpoint                     | Descripción           | Roles                      |
| -------- | ---------------------------- | --------------------- | -------------------------- |
| `GET`    | `/api/v1/roles`              | Listar roles          | SUPER_ADMIN, ADMIN, VIEWER |
| `GET`    | `/api/v1/roles/{id}`         | Obtener rol por ID    | SUPER_ADMIN, ADMIN, VIEWER |
| `GET`    | `/api/v1/roles/name/{name}`  | Buscar por nombre     | SUPER_ADMIN, ADMIN         |
| `POST`   | `/api/v1/roles`              | Crear rol             | SUPER_ADMIN                |
| `PUT`    | `/api/v1/roles/{id}`         | Actualizar rol        | SUPER_ADMIN                |
| `DELETE` | `/api/v1/roles/{id}`         | Eliminar rol (lógico) | SUPER_ADMIN                |
| `PATCH`  | `/api/v1/roles/{id}/restore` | Restaurar rol         | SUPER_ADMIN                |

### 🔑 Permisos

| Método   | Endpoint                           | Descripción               | Roles                      |
| -------- | ---------------------------------- | ------------------------- | -------------------------- |
| `GET`    | `/api/v1/permissions`              | Listar permisos           | SUPER_ADMIN, ADMIN, VIEWER |
| `GET`    | `/api/v1/permissions/{id}`         | Obtener permiso por ID    | SUPER_ADMIN, ADMIN         |
| `GET`    | `/api/v1/permissions/search`       | Buscar permisos           | SUPER_ADMIN, ADMIN         |
| `POST`   | `/api/v1/permissions`              | Crear permiso             | SUPER_ADMIN                |
| `PUT`    | `/api/v1/permissions/{id}`         | Actualizar permiso        | SUPER_ADMIN                |
| `DELETE` | `/api/v1/permissions/{id}`         | Eliminar permiso (lógico) | SUPER_ADMIN                |
| `PATCH`  | `/api/v1/permissions/{id}/restore` | Restaurar permiso         | SUPER_ADMIN                |

### 🔗 Asignaciones

| Método   | Endpoint                                       | Descripción           | Roles              |
| -------- | ---------------------------------------------- | --------------------- | ------------------ |
| `GET`    | `/api/v1/users/{userId}/roles`                 | Roles de un usuario   | SUPER_ADMIN, ADMIN |
| `POST`   | `/api/v1/users/{userId}/roles/{roleId}`        | Asignar rol a usuario | SUPER_ADMIN, ADMIN |
| `DELETE` | `/api/v1/users/{userId}/roles/{roleId}`        | Quitar rol a usuario  | SUPER_ADMIN, ADMIN |
| `GET`    | `/api/v1/roles/{roleId}/users`                 | Usuarios con un rol   | SUPER_ADMIN, ADMIN |
| `GET`    | `/api/v1/roles/{roleId}/permissions`           | Permisos de un rol    | SUPER_ADMIN, ADMIN |
| `POST`   | `/api/v1/roles/{roleId}/permissions/{permId}`  | Asignar permiso a rol | SUPER_ADMIN        |
| `DELETE` | `/api/v1/roles/{roleId}/permissions/{permId}`  | Quitar permiso a rol  | SUPER_ADMIN        |
| `GET`    | `/api/v1/users/{userId}/effective-permissions` | Permisos efectivos    | SUPER_ADMIN, ADMIN |

---

## 🚀 Instalación y Configuración

### Prerrequisitos

- **Java 17** o superior ([Descargar](https://www.oracle.com/java/technologies/downloads/))
- **Maven 3.9+** ([Descargar](https://maven.apache.org/download.cgi))
- **PostgreSQL 15+** ([Descargar](https://www.postgresql.org/download/))
- **Git** ([Descargar](https://git-scm.com/downloads))

### Instalación Paso a Paso

#### 1. Clonar el Repositorio

```bash
git clone https://github.com/tu-usuario/authentication-service.git
cd authentication-service
```

#### 2. Configurar Base de Datos PostgreSQL

```sql
-- Conectarse a PostgreSQL
psql -U postgres

-- Crear base de datos
CREATE DATABASE ms_authentication_service;

-- Crear usuario (opcional)
CREATE USER auth_user WITH PASSWORD 'tu_password_seguro';
GRANT ALL PRIVILEGES ON DATABASE ms_authentication_service TO auth_user;

-- Conectarse a la base de datos
\c ms_authentication_service

-- Ejecutar el esquema
\i src/main/resources/Database/schema.sql

-- Cargar datos iniciales
\i src/main/resources/Database/data.sql
```

#### 3. Configurar Variables de Entorno

Crear archivo `.env` en la raíz del proyecto:

```bash
# Base de Datos
DATABASE_URL=r2dbc:postgresql://localhost:5432/ms_authentication_service
DB_USERNAME=auth_user
DB_PASSWORD=tu_password_seguro

# JWT Security (IMPORTANTE: Cambiar en producción)
JWT_SECRET=tu-clave-secreta-minimo-256-bits-cambiar-en-produccion-12345678
JWT_EXPIRATION=3600000
JWT_REFRESH_EXPIRATION=86400000

# Servidor
PORT=5002
SPRING_PROFILES_ACTIVE=dev
```

**Nota de Seguridad:** Nunca subas el archivo `.env` al repositorio. Agrégalo a `.gitignore`.

#### 4. Compilar el Proyecto

```bash
# Limpiar y compilar
mvn clean install

# O sin ejecutar tests
mvn clean install -DskipTests
```

#### 5. Ejecutar la Aplicación

```bash
# Opción 1: Con Maven
mvn spring-boot:run

# Opción 2: Con Java
java -jar target/AuthenticationService-0.0.1-SNAPSHOT.jar

# Opción 3: Con variables de entorno específicas
java -DDATABASE_URL=r2dbc:postgresql://localhost:5432/ms_authentication_service \
     -DDB_USERNAME=auth_user \
     -DDB_PASSWORD=tu_password \
     -DJWT_SECRET=tu-clave-secreta \
     -jar target/AuthenticationService-0.0.1-SNAPSHOT.jar
```

#### 6. Verificar la Instalación

```bash
# Health check
curl http://localhost:5002/actuator/health

# Respuesta esperada:
# {"status":"UP"}

# Acceder a Swagger UI
# Abrir en navegador: http://localhost:5002/swagger-ui.html
```

### Instalación con Docker

#### Dockerfile

```dockerfile
FROM eclipse-temurin:17-jdk-alpine
WORKDIR /app
COPY target/AuthenticationService-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 5002
ENTRYPOINT ["java", "-jar", "app.jar"]
```

#### docker-compose.yml

```yaml
version: '3.8'

services:
  postgres:
    image: postgres:15-alpine
    container_name: auth-postgres
    environment:
      POSTGRES_DB: ms_authentication_service
      POSTGRES_USER: auth_user
      POSTGRES_PASSWORD: auth_password
       |

❌      |           | dev   d)     dev/prong (rfil de SpriE`  | PeCTIV_ANG_PROFILES `SPRI |
|     | ❌                | 5002            l servidor  | Puerto de                  T`  
| `POR❌        |   |   0      8640000   | (ms)efreshción rpiraTiempo exRATION`  | EXPIESH_ `JWT_REFR    |
|   | ❌            3600000ken (ms)  | piración to de ex    | TiempoON`      TIRA `JWT_EXPI   |
|   ✅        |       -       bits)|56a JWT (2 parve secreta       | Cla    ET`   | `JWT_SECR       |
 | ✅                    | -   datos ase deaseña de b    | Contr       WORD`  `DB_PASS    |
| ✅     |                | -   atos       e base de duario d    | Us  E`        `DB_USERNAM  |
| | ✅              -            |       C  onexión R2DBRL de c   | U       E_URL`  `DATABAS|
| --------- --------- |  ---------- |-------------------------- | --------------------------o |
| ---o | Requeridr por Defect | Valo                 ipción    | Descr           le       riab
| Vaorno
s de Entable

### Variguración ⚙️ Confi--

##```

-n -v
compose dowes
docker-menlú voy eliminar# Detener 
own
er-compose dener
dockce

# Deth-servi autgs -fose lomp
docker-co# Ver logsp -d

se u-compoockerr
dta y ejecuirConstru
# ``bash
`ker
on Doc Ejecutar c
```

####ger: brid
    drivek:etwor auth-n
 
networks:data:
es_
  postgrumes:
volrk
th-netwo
      - auetworks:   n postgres
  -   
  _on:    depends:5002"
5002
      - "s:rt2
    poT: 500 POR
     000TION: 86400FRESH_EXPIRA    JWT_RE00
  36000ION:  JWT_EXPIRAT    ion
 produccr-en--bits-cambia256nimo-secreta-mi tu-clave-WT_SECRET:      J
rdauth_passwoB_PASSWORD: r
      Dh_useut_USERNAME: ace
      DBvication_serthenti5432/ms_aus:://postgrepostgresql r2dbc:SE_URL:ABAATt:
      Donmen
    envirerviceme: auth-sainer_na
    cont build: .rvice:
   th-se
  autwork
- auth-ne     tworks:
     ned
t-initdb.oinentryp:/docker-atabaseurces/Din/reso ./src/maata
      -sql/d/postgrea:/var/libates_dpostgr      - volumes:

    2""5432:543     -   ports:
 