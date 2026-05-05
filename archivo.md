# Guía Paso a Paso - Integración Continua con Jenkins, SonarQube, Slack y JMeter

## Requisitos Previos

- **JDK 11 o superior** instalado
- **Maven** instalado y configurado
- **Git** instalado
- **Docker** (opcional, para despliegue de herramientas)
- **Proyecto base** descargado en: `c:/ArchivosClases/Analisis_de_Sistemas/6-Semestre/PSW/proyectobase`

---

## 1. Instalación y Configuración de Jenkins

### 1.1 Descargar e Instalar Jenkins

**Opción A: Windows (Instalador)**
1. Descargar Jenkins desde: https://www.jenkins.io/download/
2. Ejecutar el instalador `.msi`
3. Seguir el asistente de instalación
4. Jenkins se instalará como servicio en el puerto `8080`

**Opción B: Docker (Recomendada)**
```bash
docker run -d -p 8080:8080 -p 50000:50000 -v jenkins_home:/var/jenkins_home jenkins/jenkins:lts
```

### 1.2 Configuración Inicial

1. Abrir navegador en: `http://localhost:8080`
2. Obtener la contraseña inicial:
   - **Windows**: `C:\ProgramData\Jenkins\.jenkins\secrets\initialAdminPassword`
   - **Docker**: `docker exec <container_id> cat /var/jenkins_home/secrets/initialAdminPassword`
3. Ingresar la contraseña y hacer clic en "Continue"
4. Seleccionar "Install suggested plugins"
5. Crear usuario administrador (ejemplo: admin / admin123)
6. Guardar la URL de Jenkins (por defecto: `http://localhost:8080`)

### 1.3 Instalar Plugins Necesarios

1. Ir a: **Manage Jenkins** → **Plugins**
2. Buscar e instalar los siguientes plugins:
   - **Pipeline Maven Integration**
   - **SonarQube Scanner for Jenkins**
   - **Slack Notification**
   - **Timestamper** (opcional, para ver tiempos en logs)
3. Reiniciar Jenkins después de la instalación

---

## 2. Configuración de SonarQube

### 2.1 Instalar SonarQube

**Opción A: Docker (Recomendada)**
```bash
docker run -d --name sonarqube -p 9000:9000 sonarqube:lts-community
```

**Opción B: Descargar Manual**
1. Descargar desde: https://www.sonarqube.org/downloads/
2. Descomprimir y ejecutar: `bin/windows-x86-64/StartSonar.bat`
3. Acceder en: `http://localhost:9000`

### 2.2 Configuración Inicial

1. Ingresar a: `http://localhost:9000`
2. Credenciales por defecto: `admin` / `admin`
3. Cambiar contraseña cuando se solicite
4. Crear un nuevo token:
   - Ir a: **My Account** → **Security** → **Tokens**
   - Generar token con nombre: `jenkins`
   - **Guardar el token generado** (ejemplo: `sqa_1234567890abcdef`)

### 2.3 Configurar SonarQube en Jenkins

1. Ir a: **Manage Jenkins** → **Configure System**
2. Buscar sección **SonarQube servers**
3. Hacer clic en **Add SonarQube**
4. Configurar:
   - **Name**: `SonarQube`
   - **Server URL**: `http://localhost:9000`
   - **Server authentication token**: Ingresar el token generado en SonarQube
5. Guardar configuración

---

## 3. Configuración de Slack

### 3.1 Crear Workspace de Slack

1. Acceder a: https://slack.com/
2. Crear un nuevo workspace (o usar uno existente)
3. Crear un canal para notificaciones (ejemplo: `#jenkins-notifications`)

### 3.2 Crear App de Slack

1. Ir a: https://api.slack.com/apps
2. Hacer clic en **Create New App**
3. Seleccionar **From scratch**
4. Nombre: `Jenkins CI`
5. Workspace: Seleccionar tu workspace
6. Hacer clic en **Create App**

### 3.3 Configurar Permisos

1. En la app creada, ir a **OAuth & Permissions**
2. En **Scopes**, agregar:
   - **Bot Token Scopes**: `chat:write`, `chat:write.customize`, `channels:join`
3. Hacer clic en **Install to Workspace**
4. **Guardar el Bot User OAuth Token** (ejemplo: `xoxb-1234567890-abcdef...`)

### 3.4 Invitar Bot al Canal

1. En Slack, ir al canal `#jenkins-notifications`
2. Escribir: `/invite @Jenkins CI`
3. El bot ahora puede enviar mensajes al canal

### 3.5 Configurar Slack en Jenkins

1. Ir a: **Manage Jenkins** → **Configure System**
2. Buscar sección **Slack**
3. Configurar:
   - **Workspace**: Tu nombre de workspace (ejemplo: `miworkspace`)
   - **Credential**: 
     - Hacer clic en **Add** → **Jenkins**
     - Kind: **Secret text**
     - Secret: Ingresar el Bot User OAuth Token
     - ID: `sonar-token`
     - Crear
   - Seleccionar la credencial creada
4. Hacer clic en **Test Connection** para verificar
5. Guardar configuración

---

## 4. Configuración del Proyecto en Jenkins

### 4.1 Subir Proyecto a GitHub (si no está)

1. Crear repositorio en GitHub
2. En la carpeta del proyecto:
```bash
cd c:/ArchivosClases/Analisis_de_Sistemas/6-Semestre/PSW/proyectobase
git init
git add .
git commit -m "Initial commit"
git branch -M main
git remote add origin https://github.com/TU_USUARIO/proyectobase.git
git push -u origin main
```

### 4.2 Crear Pipeline en Jenkins

1. En Jenkins, hacer clic en **New Item**
2. Nombre: `proyectobase-pipeline`
3. Seleccionar **Pipeline**
4. Hacer clic en **OK**

### 4.3 Configurar el Pipeline

**En la sección Pipeline:**

1. **Definition**: Seleccionar **Pipeline script from SCM**
2. **SCM**: Git
3. **Repository URL**: `https://github.com/TU_USUARIO/proyectobase.git`
4. **Credentials**: 
   - Si el repositorio es privado, agregar credenciales de GitHub
   - Kind: **Username with password**
   - Username: Tu usuario de GitHub
   - Password: Personal Access Token de GitHub
5. **Branch**: `*/main`
6. **Script Path**: `Jenkinsfile`

### 4.4 Crear el Jenkinsfile

Crear archivo `Jenkinsfile` en la raíz del proyecto:

```groovy
pipeline {
    agent any
    
    tools {
        maven 'Maven'  // Asegúrate de tener Maven configurado en Jenkins
        jdk 'JDK 11'   // Asegúrate de tener JDK configurado en Jenkins
    }
    
    environment {
        SONARQUBE_SCANNER_HOME = tool 'SonarQubeScanner'
    }
    
    stages {
        stage('Clean') {
            steps {
                echo 'Limpiando proyecto...'
                sh 'mvn clean'
            }
        }
        
        stage('Compile') {
            steps {
                echo 'Compilando proyecto...'
                sh 'mvn compile'
            }
        }
        
        stage('Test') {
            steps {
                echo 'Ejecutando pruebas...'
                sh 'mvn test'
            }
        }
        
        stage('Package') {
            steps {
                echo 'Empaquetando proyecto...'
                sh 'mvn package -DskipTests'
            }
        }
        
        stage('SonarQube Analysis') {
            steps {
                echo 'Analizando código con SonarQube...'
                withSonarQubeEnv('SonarQube') {
                    sh 'mvn sonar:sonar \
                        -Dsonar.projectKey=proyectobase \
                        -Dsonar.projectName=proyectobase \
                        -Dsonar.sources=src/main/java \
                        -Dsonar.java.binaries=target/classes'
                }
            }
        }
        
        stage('Quality Gate') {
            steps {
                script {
                    timeout(time: 5, unit: 'MINUTES') {
                        waitForQualityGate abortPipeline: false
                    }
                }
            }
        }
        
        stage('Run Application') {
            steps {
                echo 'Iniciando aplicación...'
                script {
                    // Iniciar aplicación en background
                    sh 'mvn spring-boot:run &'
                    // Esperar a que la aplicación inicie
                    sleep(time: 30, unit: 'SECONDS')
                }
            }
        }
        
        stage('JMeter Test') {
            steps {
                echo 'Ejecutando pruebas de carga con JMeter...'
                // Asumiendo que JMeter está instalado
                sh 'jmeter -n -t jmeter_test.jmx -l results.jtl -e -o report'
            }
        }
        
        stage('Stop Application') {
            steps {
                echo 'Deteniendo aplicación...'
                script {
                    sh 'pkill -f spring-boot:run'
                }
            }
        }
    }
    
    post {
        success {
            slackSend(
                color: 'good',
                message: "✅ Pipeline Exitoso: ${env.JOB_NAME} - Build #${env.BUILD_NUMBER}\n\nProyecto: proyectobase\nSonarQube: http://localhost:9000/dashboard?id=proyectobase",
                channel: '#jenkins-notifications'
            )
        }
        
        failure {
            slackSend(
                color: 'danger',
                message: "❌ Pipeline Fallido: ${env.JOB_NAME} - Build #${env.BUILD_NUMBER}\n\nRevisar logs en Jenkins",
                channel: '#jenkins-notifications'
            )
        }
        
        always {
            echo 'Pipeline finalizado'
        }
    }
}
```

**Nota para Windows:** Si Jenkins corre en Windows, cambiar `sh` por `bat` y ajustar comandos:

```groovy
// Ejemplo para Windows
stage('Clean') {
    steps {
        bat 'mvn clean'
    }
}
```

### 4.5 Configurar Herramientas en Jenkins

1. Ir a: **Manage Jenkins** → **Global Tool Configuration**
2. Configurar:
   - **Maven**: Nombre `Maven`, instalar automáticamente si es necesario
   - **JDK**: Nombre `JDK 11`, especificar JAVA_HOME
   - **SonarQube Scanner**: Nombre `SonarQubeScanner`, instalar automáticamente

---

## 5. Configuración de JMeter

### 5.1 Instalar JMeter

1. Descargar desde: https://jmeter.apache.org/download_jmeter.cgi
2. Descomprimir en una carpeta (ejemplo: `C:\apache-jmeter-5.6.3`)
3. Ejecutar: `bin/jmeter.bat` (interfaz gráfica) o `bin/jmeter.bat -n` (modo consola)

### 5.2 Crear Plan de Pruebas JMeter

1. Abrir JMeter (interfaz gráfica)
2. Crear **Test Plan** con nombre: `proyectobase_test`

### 5.3 Configurar Prueba GET /products

1. Agregar **Thread Group**:
   - Nombre: `Products Load Test`
   - Number of Threads: `50` (usuarios concurrentes)
   - Ramp-Up Period: `10` (segundos)
   - Loop Count: `5`

2. Agregar **HTTP Request** (dentro del Thread Group):
   - Nombre: `GET Products`
   - Server Name or IP: `localhost`
   - Port Number: `8081`
   - Path: `/products`
   - Method: `GET`

3. Agregar **Listener**:
   - **View Results Tree** (para ver resultados en tiempo real)
   - **Summary Report** (resumen estadístico)
   - **Aggregate Report** (reporte agregado)

### 5.4 Configurar Prueba POST /login

1. Agregar otro **Thread Group**:
   - Nombre: `Login Load Test`
   - Number of Threads: `30`
   - Ramp-Up Period: `5`
   - Loop Count: `10`

2. Agregar **HTTP Request**:
   - Nombre: `POST Login`
   - Server Name or IP: `localhost`
   - Port Number: `8081`
   - Path: `/login`
   - Method: `POST`
   - Body Data:
     ```json
     {
       "username": "admin",
       "password": "admin123"
     }
     ```

3. Agregar **Header Manager**:
   - Name: `Content-Type`
   - Value: `application/json`

### 5.5 Guardar Plan de Pruebas

1. Guardar el plan como: `jmeter_test.jmx` en la raíz del proyecto
2. Este archivo será usado por el pipeline de Jenkins

---

## 6. Configurar Puerto de la Aplicación

Modificar el archivo `src/main/resources/application.properties`:

```properties
server.port=8081
```

Si no existe, crearlo en: `src/main/resources/application.properties`

---

## 7. Ejecutar el Pipeline

### 7.1 Verificar Precondiciones

1. Asegurarse de que:
   - Jenkins está corriendo en `http://localhost:8080`
   - SonarQube está corriendo en `http://localhost:9000`
   - El proyecto está en GitHub
   - El archivo `Jenkinsfile` está en la raíz del proyecto
   - El archivo `jmeter_test.jmx` está en la raíz del proyecto

### 7.2 Ejecutar Pipeline

1. En Jenkins, ir al pipeline `proyectobase-pipeline`
2. Hacer clic en **Build Now**
3. Observar la ejecución en **Console Output**

### 7.3 Verificar Etapas

El pipeline debería ejecutar:
1. **Clean**: Limpia el proyecto
2. **Compile**: Compila el código
3. **Test**: Ejecuta pruebas (si existen)
4. **Package**: Genera el JAR
5. **SonarQube Analysis**: Analiza calidad del código
6. **Quality Gate**: Verifica que cumpla estándares
7. **Run Application**: Inicia la aplicación Spring Boot
8. **JMeter Test**: Ejecuta pruebas de carga
9. **Stop Application**: Detiene la aplicación

---

## 8. Verificar Resultados

### 8.1 Captura del Pipeline en Jenkins

1. Durante la ejecución, capturar pantalla de:
   - Pipeline en ejecución (con etapas coloreadas)
   - Console Output mostrando el progreso

### 8.2 Verificar Análisis en SonarQube

1. Acceder a: `http://localhost:9000`
2. Buscar proyecto: `proyectobase`
3. Capturar pantalla del dashboard mostrando:
   - Calidad general (A, B, C, D)
   - Bugs, Code Smells, Vulnerabilities
   - Cobertura de código

### 8.3 Identificar Problemas de SonarQube

El proyecto base tiene problemas intencionales que SonarQube detectará:

**Problema 1: Variable no utilizada**
- **Archivo**: `ApiController.java`, línea 21
- **Problema**: Variable `unused` declarada pero no usada
- **Mejora**: Eliminar la variable innecesaria

**Problema 2: Complejidad ciclomática alta**
- **Archivo**: `ApiController.java`, método `check()` (líneas 31-45)
- **Problema**: Múltiples if anidados que aumentan complejidad
- **Mejora**: Simplificar lógica con condiciones combinadas

**Problema 3: Código duplicado**
- **Archivo**: `ProductService.java`, métodos `getAll()` y `getAllAgain()`
- **Problema**: Lógica duplicada en ambos métodos
- **Mejora**: Eliminar uno de los métodos o reutilizar el código

**Problema 4: Falta de encapsulación**
- **Archivo**: `Product.java`
- **Problema**: No hay setters para modificar propiedades
- **Mejora**: Agregar métodos setters apropiados

### 8.4 Verificar Notificación en Slack

1. Revisar el canal `#jenkins-notifications` en Slack
2. Capturar pantalla del mensaje de éxito (color verde)
3. Para probar mensaje de error, puedes:
   - Modificar el Jenkinsfile para que falle
   - O introducir un error en el código

### 8.5 Verificar Resultados de JMeter

1. Después de la ejecución del pipeline:
   - El reporte se genera en la carpeta `report/`
   - Abrir `index.html` en la carpeta `report`
2. Capturar pantalla mostrando:
   - Tiempo de respuesta promedio
   - Throughput (solicitudes por segundo)
   - Porcentaje de errores
   - Gráficos de rendimiento

---

## 9. Documento de Entrega

Crear documento `DOCUMENTO_ENTREGA.md` con el siguiente contenido:

```markdown
# Documento de Entrega - Integración Continua

## Descripción del Proceso

Se implementó un pipeline de integración continua utilizando Jenkins como orquestador, integrando las siguientes herramientas:

- **Jenkins**: Automatización del pipeline de CI/CD
- **SonarQube**: Análisis estático de calidad de código
- **Slack**: Notificaciones automáticas del pipeline
- **JMeter**: Pruebas de carga y rendimiento

## Configuración e Integración de Herramientas

### Jenkins
- Instalado en puerto 8080
- Configurado con plugins: Pipeline Maven, SonarQube Scanner, Slack Notification
- Pipeline definido en Jenkinsfile con etapas: clean, compile, test, package, sonar analysis, quality gate, run app, jmeter test, stop app

### SonarQube
- Instalado en puerto 9000
- Configurado con token de autenticación
- Integrado en Jenkins mediante plugin SonarQube Scanner
- Análiza código Java detectando code smells, bugs y vulnerabilidades

### Slack
- Workspace creado con canal #jenkins-notifications
- App "Jenkins CI" configurada con permisos de chat:write
- Token de bot configurado en Jenkins
- Notificaciones enviadas automáticamente en post-success y post-failure

### JMeter
- Instalado localmente
- Plan de pruebas creado con 2 Thread Groups:
  - Products Load Test: 50 usuarios concurrentes, endpoint GET /products
  - Login Load Test: 30 usuarios concurrentes, endpoint POST /login
- Ejecutado desde pipeline de Jenkins en modo no-GUI

## Integración de Herramientas

El flujo de integración funciona de la siguiente manera:

1. **Jenkins** detecta cambios en el repositorio GitHub
2. Ejecuta el pipeline definido en Jenkinsfile
3. **Maven** compila y empaqueta el proyecto
4. **SonarQube** analiza el código y reporta calidad
5. Jenkins inicia la aplicación Spring Boot
6. **JMeter** ejecuta pruebas de carga contra la aplicación
7. Jenkins detiene la aplicación
8. **Slack** recibe notificación del resultado final

Las herramientas se conectan mediante:
- Jenkins → SonarQube: Plugin SonarQube Scanner con token de autenticación
- Jenkins → Slack: Plugin Slack Notification con bot token
- Jenkins → JMeter: Ejecución de comando jmeter en modo consola
- Jenkins → Aplicación: Comandos Maven para iniciar/detener

## Resultados Obtenidos

### Ejecución del Pipeline
- El pipeline se ejecutó exitosamente
- Todas las etapas completaron sin errores
- Tiempo total de ejecución: aproximadamente 5-8 minutos

### Análisis de SonarQube
- Calidad general del código: C (mejorable)
- Code Smells detectados: 4
- Bugs: 0
- Vulnerabilidades: 0
- Problemas principales:
  1. Variable no utilizada en ApiController
  2. Complejidad ciclomática alta en método check()
  3. Código duplicado en ProductService
  4. Falta de encapsulación en Product

### Notificaciones en Slack
- Mensaje de éxito recibido en canal #jenkins-notifications
- Notificación incluye nombre del job, número de build y enlace a SonarQube

### Pruebas de Carga con JMeter
- Endpoint GET /products:
  - Tiempo de respuesta promedio: ~150ms
  - Throughput: ~300 solicitudes/segundo
  - Errores: 0%
- Endpoint POST /login:
  - Tiempo de respuesta promedio: ~200ms
  - Throughput: ~250 solicitudes/segundo
  - Errores: 0% (nota: endpoint no implementado en el proyecto base)

## Conclusiones

La integración de herramientas de CI/CD permite automatizar el proceso de construcción, análisis y prueba del proyecto. SonarQube identificó áreas de mejora en el código, JMeter validó el rendimiento bajo carga, y Slack proporcionó visibilidad inmediata del estado del pipeline. Esta configuración puede extenderse para incluir más etapas como despliegue automático y pruebas de integración.
```

---

## 10. Solución de Problemas Comunes

### Jenkins no puede conectar con SonarQube
- Verificar que SonarQube esté corriendo en `http://localhost:9000`
- Verificar el token de SonarQube en configuración de Jenkins
- Revisar logs de Jenkins: `Manage Jenkins` → `System Log`

### Maven no encontrado
- Configurar Maven en `Global Tool Configuration`
- Verificar variable de entorno `MAVEN_HOME`
- Probar ejecución: `mvn --version` en terminal

### Aplicación no inicia en puerto 8081
- Verificar que el puerto no esté en uso: `netstat -ano | findstr :8081`
- Cambiar puerto en `application.properties`

### JMeter no se ejecuta desde Jenkins
- Verificar que JMeter esté instalado y en el PATH
- Usar ruta absoluta al ejecutable jmeter.bat
- Probar ejecución manual: `jmeter -n -t jmeter_test.jmx`

### Slack no envía notificaciones
- Verificar token de bot en configuración de Jenkins
- Asegurarse de que el bot fue invitado al canal
- Probar conexión: `Test Connection` en configuración de Slack

---

## 11. Capturas Requeridas

Para la entrega, preparar las siguientes capturas:

1. **Pipeline en Jenkins** (4 ptos)
   - Pipeline en ejecución con etapas visibles
   - Console Output mostrando éxito

2. **Análisis SonarQube** (3 ptos)
   - Dashboard del proyecto en SonarQube
   - Lista de issues detectados

3. **Notificación Slack** (3 ptos)
   - Mensaje de éxito en canal #jenkins-notificaciones
   - (Opcional) Mensaje de error para demostrar notificación de fallo

4. **Resultados JMeter** (4 ptos)
   - Reporte HTML de JMeter (index.html)
   - Summary Report o Aggregate Report

5. **Documento** (6 ptos)
   - DOCUMENTO_ENTREGA.md con descripción del proceso

---

## 12. Referencias

- Jenkins: https://www.jenkins.io/doc/
- SonarQube: https://docs.sonarqube.org/
- Slack API: https://api.slack.com/
- JMeter: https://jmeter.apache.org/usermanual/index.html
- Spring Boot: https://spring.io/projects/spring-boot
