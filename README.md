<p align="center">
  <img src="https://img.shields.io/badge/Java-17-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java 17"/>
  <img src="https://img.shields.io/badge/Spring_Boot-3.5-6DB33F?style=for-the-badge&logo=spring-boot&logoColor=white" alt="Spring Boot"/>
  <img src="https://img.shields.io/badge/PostgreSQL-316192?style=for-the-badge&logo=postgresql&logoColor=white" alt="PostgreSQL"/>
  <img src="https://img.shields.io/badge/Docker-2496ED?style=for-the-badge&logo=docker&logoColor=white" alt="Docker"/>
  <img src="https://img.shields.io/badge/JWT-000000?style=for-the-badge&logo=JSON%20web%20tokens&logoColor=white" alt="JWT"/>
</p>

<h1 align="center">🔐 Authentication Service</h1>

<p align="center">
  <strong>A reactive microservice for authentication and authorization</strong>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Status-Active-success?style=flat-square" alt="Status"/>
  <img src="https://img.shields.io/badge/License-MIT-blue?style=flat-square" alt="License"/>
  <img src="https://img.shields.io/badge/Port-5002-orange?style=flat-square" alt="Port"/>
</p>

---

## 📋 Table of Contents

- [🔧 Tech Stack](#-tech-stack)
- [✅ Project Purpose](#-project-purpose)
- [📁 Repository Structure](#-repository-structure)
- [🚀 Quick Start](#-quick-start)
- [🐳 Docker](#-docker)
- [🌐 API Endpoints](#-api-endpoints)
- [📝 English Task: Using Imperatives, Should in IT](#-english-task-using-imperatives-should-in-it)
- [👨‍💻 Author](#-author)

---

## 🔧 Tech Stack

<table>
  <tr>
    <td align="center"><img src="https://cdn.jsdelivr.net/gh/devicons/devicon/icons/java/java-original.svg" width="40"/><br><strong>Java 17</strong></td>
    <td align="center"><img src="https://cdn.jsdelivr.net/gh/devicons/devicon/icons/spring/spring-original.svg" width="40"/><br><strong>Spring Boot</strong></td>
    <td align="center"><img src="https://cdn.jsdelivr.net/gh/devicons/devicon/icons/postgresql/postgresql-original.svg" width="40"/><br><strong>PostgreSQL</strong></td>
    <td align="center"><img src="https://cdn.jsdelivr.net/gh/devicons/devicon/icons/docker/docker-original.svg" width="40"/><br><strong>Docker</strong></td>
  </tr>
</table>

|       Technology       | Description                      |
| :--------------------: | -------------------------------- |
|     ☕ **Java 17**     | Backend runtime environment      |
| 🍃 **Spring Boot 3.5** | Reactive framework with WebFlux  |
|   🐘 **PostgreSQL**    | Relational database (Neon Cloud) |
|       🔑 **JWT**       | Token-based authentication       |
|     🐳 **Docker**      | Container platform               |
|     📖 **Swagger**     | API documentation                |

---

## ✅ Project Purpose

This microservice is part of the **Municipal PRS (Social Responsibility Project)** and provides a **complete authentication and authorization system**. It serves as the security backbone for managing user identities, access control, and secure API communications across all municipal services.

### 🎯 Key Features

- 👤 **User management** — Registration, profile updates, and account lifecycle control
- 🎭 **Role-based access control (RBAC)** — Flexible role assignment with hierarchical permissions
- 🔒 **Permission handling** — Fine-grained access control for protected resources
- ⚡ **Reactive programming with Spring WebFlux** — Non-blocking, high-performance async operations
- 🛡️ **JWT Authentication** — Secure, stateless token-based authentication

### 🗃️ Database Tables

| Table | Description |
|:---:|---|
| 👤 `persons` | Personal information (documents, contact details, address) |
| 🔑 `users` | User accounts with credentials, status, and login tracking |
| 🎭 `roles` | System and custom roles for access control |
| 🔒 `permissions` | Module-action-resource based permissions |
| 🔗 `users_roles` | Many-to-many relationship between users and roles |
| 🔗 `roles_permissions` | Many-to-many relationship between roles and permissions |

---

## 📁 Repository Structure

```
📦 AuthenticationService
├── 📂 src/
│   ├── 📂 main/
│   │   ├── 📂 java/.../AuthenticationService/
│   │   │   ├── 📂 config/        # ⚙️ App configurations
│   │   │   ├── 📂 controller/    # 🎮 REST API endpoints
│   │   │   ├── 📂 dto/           # 📦 Data Transfer Objects
│   │   │   ├── 📂 model/         # 🗃️ Entity models
│   │   │   ├── 📂 repository/    # 💾 Database repositories
│   │   │   ├── 📂 security/      # 🔐 JWT & Security filters
│   │   │   └── 📂 service/       # 🧠 Business logic
│   │   └── 📂 resources/
│   │       ├── 📄 application.yml
│   │       └── 📂 Database/      # 📊 SQL scripts
│   └── 📂 test/                  # 🧪 Unit tests
├── 🐳 Dockerfile
├── 📄 pom.xml
└── 📖 README.md                  # ← You are here
```

---

## 🚀 Quick Start

```bash
# Clone the repository
git clone https://github.com/FERNANDO-MENCIA-51/Imperactives.git

# Navigate to project
cd Imperactives

# Run with Maven
./mvnw spring-boot:run
```

---

## 🐳 Docker

```bash
# Build image
docker build -t authentication-service .

# Run container
docker run -p 5002:5002 authentication-service
```

| Service         | URL                                                   |
| --------------- | ----------------------------------------------------- |
| 🌐 Application  | `http://localhost:5002`                               |
| 📖 Swagger UI   | `http://localhost:5002/webjars/swagger-ui/index.html` |
| 💚 Health Check | `http://localhost:5002/actuator/health`               |

---

## 🌐 API Endpoints

| Module | Endpoint             | Description                     |
| :----: | -------------------- | ------------------------------- |
|   🔑   | `/api/auth/*`        | Authentication (login, refresh) |
|   👤   | `/api/users/*`       | User management                 |
|   👥   | `/api/persons/*`     | Person data                     |
|   🎭   | `/api/roles/*`       | Role management                 |
|   🔒   | `/api/permissions/*` | Permission control              |

---

<br>

<h2 align="center">📝 ENGLISH TASK: Using Imperatives, Should in IT</h2>

<p align="center">
  <img src="https://img.shields.io/badge/📚_TASK-ENGLISH_CLASS-purple?style=for-the-badge" alt="Task"/>
</p>

---

### 🛠️ Setup Instructions (Imperatives)

> **Imperatives** are direct commands that tell someone what to do.

| Step | Command                                                            | Description                          |
| :--: | ------------------------------------------------------------------ | ------------------------------------ |
|  1️⃣  | `git clone https://github.com/FERNANDO-MENCIA-51/Imperactives.git` | **Clone** the repository             |
|  2️⃣  | `cd Imperactives`                                                  | **Navigate** into the project folder |
|  3️⃣  | `./mvnw spring-boot:run`                                           | **Run** the application with Maven   |
|  4️⃣  | `docker build -t authentication-service .`                         | **Build** the Docker image           |
|  5️⃣  | `docker run -p 5002:5002 authentication-service`                   | **Start** the container              |

---

### 🧩 How to Use the App (Advice with "should")

> **"Should"** is used to give advice or recommendations.

| Advice                                                                                                        |
| ------------------------------------------------------------------------------------------------------------- |
| ✅ You **should** open `http://localhost:5002/webjars/swagger-ui/index.html` to access the API documentation. |
| ✅ You **should** configure environment variables before running in production.                               |
| ✅ You **should** use the `/api/auth/login` endpoint to obtain a JWT token.                                   |
| ✅ You **should** include the token in the `Authorization` header for protected endpoints.                    |
| ✅ You **should** check the health endpoint at `/actuator/health` to verify the service status.               |

---

### 🚀 Environment Variables (Must & Need To)

> **"Must"** and **"Need to"** express obligation or necessity.

| Requirement                                                                       |
| --------------------------------------------------------------------------------- |
| ⚠️ You **must** set `DATABASE_URL` with your PostgreSQL connection string.        |
| ⚠️ You **must** set `JWT_SECRET` with a secure secret key (min 256 bits).         |
| ⚠️ You **need to** configure `DB_USERNAME` and `DB_PASSWORD` for database access. |
| ⚠️ You **need to** enable CORS in production for frontend access.                 |

---

### 💡 Best Practices & Tips (Should)

| Tip                                                                           |
| ----------------------------------------------------------------------------- |
| 💡 You **should** write unit tests for all services.                          |
| 💡 You **should** document any new REST endpoints in Swagger.                 |
| 💡 You **should** run `./mvnw clean` before each build.                       |
| 💡 You **should** use environment variables instead of hardcoded credentials. |

---

<br>

## 👨‍💻 Author

<p align="center">
  <img src="https://img.shields.io/badge/Author-Luis_Mencia-blue?style=for-the-badge&logo=github" alt="Author"/>
</p>

<p align="center">
  <strong>Luis Mencia</strong><br>
  📚 Systems Analysis Student
</p>

---

<p align="center">
  <strong>⭐ If you found this project helpful, please give it a star! ⭐</strong>
</p>
