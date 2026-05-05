pipeline {
    agent any
    
    environment {
        // Credencial configurada en Jenkins para Slack
        SLACK_CREDENTIAL_ID = 'slack-token'
        // Canal de destino
        SLACK_CHANNEL = '#jenkins-notifications'
        // Definicion de colores
        COLOR_START = '#FFFF00' // Amarillo
        COLOR_SUCCESS = 'good'   // Verde
        COLOR_FAILURE = 'danger' // Rojo
    }
    
    stages {
        stage('Notificar Inicio') {
            steps {
                slackSend(
                    channel: env.SLACK_CHANNEL,
                    tokenCredentialId: env.SLACK_CREDENTIAL_ID,
                    color: env.COLOR_START,
                    message: "Iniciando Pipeline para ProyectoBase - Integracion Continua\\nBuild: #${env.BUILD_NUMBER}\\nIniciado por: ${env.USER_ID ?: 'Jenkins'}"
                )
            }
        }
        
        stage('Clean') {
            steps {
                echo 'Limpiando proyecto...'
                bat 'mvn clean'
            }
        }
        
        stage('Compile') {
            steps {
                echo 'Compilando proyecto...'
                bat 'mvn compile'
            }
        }
        
        stage('Test') {
            steps {
                echo 'Ejecutando pruebas...'
                bat 'mvn test'
            }
        }
        
        stage('Package') {
            steps {
                echo 'Empaquetando proyecto...'
                bat 'mvn package -DskipTests'
            }
        }
        
        stage('SonarQube Analysis') {
            steps {
                echo 'Analizando codigo con SonarQube...'
                withSonarQubeEnv('SonarQube') {
                    bat 'mvn sonar:sonar -Dsonar.projectKey=proyectobase -Dsonar.projectName=proyectobase -Dsonar.sources=src/main/java -Dsonar.java.binaries=target/classes'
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
                echo 'Iniciando aplicacion...'
                script {
                    bat 'start /B mvn spring-boot:run'
                    sleep(time: 45, unit: 'SECONDS')
                }
            }
        }
        
        stage('JMeter Test') {
            steps {
                echo 'Ejecutando pruebas de carga con JMeter...'
                script {
                    // Asumiendo que JMeter esta instalado en C:\apache-jmeter-5.6.3
                    // Ajustar la ruta segun tu instalacion
                    bat 'C:\\apache-jmeter-5.6.3\\bin\\jmeter.bat -n -t jmeter_test.jmx -l results.jtl -e -o report'
                }
            }
        }
        
        stage('Stop Application') {
            steps {
                echo 'Deteniendo aplicacion...'
                script {
                    bat 'taskkill /F /IM java.exe'
                }
            }
        }
    }
    
    post {
        success {
            slackSend(
                channel: env.SLACK_CHANNEL,
                tokenCredentialId: env.SLACK_CREDENTIAL_ID,
                color: env.COLOR_SUCCESS,
                message: "Exito en ProyectoBase - Integracion Continua\\nEstado: Finalizado Correctamente\\nBuild: #${env.BUILD_NUMBER}\\nSonarQube: http://localhost:9000/dashboard?id=proyectobase\\nDetalles: ${env.RUN_DISPLAY_URL}"
            )
        }
        failure {
            slackSend(
                channel: env.SLACK_CHANNEL,
                tokenCredentialId: env.SLACK_CREDENTIAL_ID,
                color: env.COLOR_FAILURE,
                message: "Fallo en ProyectoBase - Integracion Continua\\nEstado: Error detectado\\nBuild: #${env.BUILD_NUMBER}\\nRevisar logs: ${env.RUN_DISPLAY_URL}"
            )
        }
        aborted {
            slackSend(
                channel: env.SLACK_CHANNEL,
                tokenCredentialId: env.SLACK_CREDENTIAL_ID,
                color: 'warning',
                message: "Pipeline Abortado en ProyectoBase - Integracion Continua\\nBuild: #${env.BUILD_NUMBER}"
            )
        }
        always {
            echo 'Pipeline finalizado'
        }
    }
}
