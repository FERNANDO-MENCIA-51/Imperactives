pipeline {
    agent any

    tools {
        maven 'Maven'
        jdk 'JDK 17'
    }

    environment {
        SONARQUBE_SCANNER_HOME = tool 'SonarQubeScanner'
    }

    stages {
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
                    bat '''
                        mvn sonar:sonar ^
                        -Dsonar.projectKey=proyectobase ^
                        -Dsonar.projectName=proyectobase ^
                        -Dsonar.sources=src/main/java ^
                        -Dsonar.java.binaries=target/classes
                    '''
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
                powershell '''
                    $p = Start-Process -FilePath "mvn" -ArgumentList "spring-boot:run" -PassThru
                    $p.Id | Out-File -FilePath "app.pid" -Encoding ascii -Force
                    Start-Sleep -Seconds 30
                '''
            }
        }

        stage('JMeter Test') {
            when {
                expression { fileExists('jmeter_test.jmx') }
            }
            steps {
                echo 'Ejecutando pruebas de carga con JMeter...'
                bat 'jmeter -n -t jmeter_test.jmx -l results.jtl -e -o report'
            }
        }

        stage('Stop Application') {
            steps {
                echo 'Deteniendo aplicacion...'
                powershell '''
                    if (Test-Path "app.pid") {
                        $pidValue = Get-Content "app.pid" | Select-Object -First 1
                        if ($pidValue) {
                            Stop-Process -Id $pidValue -Force -ErrorAction SilentlyContinue
                        }
                        Remove-Item "app.pid" -Force -ErrorAction SilentlyContinue
                    }
                '''
            }
        }
    }

    post {
        success {
            script {
                if (env.SLACK_AVAILABLE?.toBoolean()) {
                    slackSend(
                        color: 'good',
                        message: "Pipeline Exitoso: ${env.JOB_NAME} - Build #${env.BUILD_NUMBER}\\nProyecto: proyectobase\\nSonarQube: http://localhost:9000/dashboard?id=proyectobase",
                        channel: '#jenkins-notifications'
                    )
                } else {
                    echo 'Build exitoso (Slack no configurado).'
                }
            }
        }

        failure {
            script {
                if (env.SLACK_AVAILABLE?.toBoolean()) {
                    slackSend(
                        color: 'danger',
                        message: "Pipeline Fallido: ${env.JOB_NAME} - Build #${env.BUILD_NUMBER}\\nRevisar logs en Jenkins",
                        channel: '#jenkins-notifications'
                    )
                } else {
                    echo 'Build fallido (Slack no configurado).'
                }
            }
        }

        always {
            echo 'Pipeline finalizado'
        }
    }
}
