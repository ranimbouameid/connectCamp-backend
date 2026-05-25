pipeline {
    agent any

    environment {
        MAVEN_CACHE  = "/var/lib/jenkins/.m2/repository"
        MAVEN_OPTS   = "-Dmaven.repo.local=${MAVEN_CACHE}"

        DOCKERHUB_USER  = "hafedhhammami6560"
        IMAGE_NAME      = "${DOCKERHUB_USER}/campway-backend"
        IMAGE_TAG       = "${BUILD_NUMBER}"
        IMAGE_LATEST    = "${IMAGE_NAME}:latest"
        IMAGE_VERSIONED = "${IMAGE_NAME}:${IMAGE_TAG}"
    }

    stages {

        // ── 1. Checkout ────────────────────────────────────────────────
        stage('Checkout') {
            steps {
                echo 'Recuperation du code depuis GitHub...'
                git branch: 'main',
                    credentialsId: 'github-credentials',
                    url: 'https://github.com/Ghofran2212/Esprit-PiDev-SE-4SE2-2526-CampWay-Backend.git'
            }
        }

        // ── 2. Compilation ─────────────────────────────────────────────
        stage('Compilation') {
            steps {
                echo 'Compilation du projet...'
                sh "mvn clean compile -DskipTests"
            }
        }

        // ── 3. Unit Tests + Coverage ───────────────────────────────────
        stage('Unit Tests') {
            steps {
                echo 'Execution des tests unitaires JUnit + rapport JaCoCo...'
                sh "mvn verify"
            }
            post {
                always {
                    junit testResults: '**/target/surefire-reports/*.xml',
                          allowEmptyResults: true

                    archiveArtifacts artifacts: '**/target/site/jacoco/**/*',
                          allowEmptyArchive: true, fingerprint: true
                }
            }
        }

        // ── 4. SonarQube Analysis ──────────────────────────────────────
        stage('SonarQube Analysis') {
            steps {
                withSonarQubeEnv('SonarQube') {
                    withCredentials([string(credentialsId: 'sonar-token', variable: 'SONAR_TOKEN')]) {
                        sh """
                            mvn sonar:sonar \
                                -DskipTests \
                                -Dsonar.token=${SONAR_TOKEN}
                        """
                    }
                }
            }
        }

        // ── 5. Quality Gate ────────────────────────────────────────────
        stage('Quality Gate') {
            steps {
                timeout(time: 5, unit: 'MINUTES') {
                    waitForQualityGate abortPipeline: true
                }
            }
        }

        // ── 6. Package ─────────────────────────────────────────────────
        stage('Package') {
            steps {
                echo 'Creation du JAR...'
                sh "mvn package -DskipTests"
            }
            post {
                success {
                    archiveArtifacts artifacts: '**/target/*.jar', fingerprint: true
                }
            }
        }

        // ── 7. Docker Build ────────────────────────────────────────────
        stage('Docker Build') {
            steps {
                echo "Construction de l'image Docker: ${IMAGE_VERSIONED}"
                sh """
                    docker build \
                        --target runtime \
                        -t ${IMAGE_VERSIONED} \
                        -t ${IMAGE_LATEST} \
                        .
                """
            }
        }

        // ── 8. Docker Push ─────────────────────────────────────────────
        stage('Docker Push') {
            steps {
                echo "Push de l'image vers Docker Hub..."
                withCredentials([usernamePassword(
                    credentialsId: 'dockerhub-credentials',
                    usernameVariable: 'DOCKER_USER',
                    passwordVariable: 'DOCKER_PASS'
                )]) {
                    retry(3) {
                        sh '''
                            echo "$DOCKER_PASS" | docker login -u "$DOCKER_USER" --password-stdin
                        ''' + """
                            docker push ${IMAGE_VERSIONED}
                            docker push ${IMAGE_LATEST}
                        """ + '''
                            docker logout
                        '''
                    }
                }
            }
        }

        // ── 9. Deploy ──────────────────────────────────────────────────
        stage('Deploy') {
            steps {
                echo 'Deploiement via docker-compose...'
                sh """
                    docker compose pull backend
                    docker compose up -d --no-build backend
                """
            }
        }
    }

    // ── Global post actions ────────────────────────────────────────────
    post {
        success {
            echo "Pipeline termine avec succes ! Image: ${IMAGE_VERSIONED}"
        }
        failure {
            echo 'Le pipeline a echoue. Consultez les logs.'
        }
        always {
            script {
                sh "docker image prune -f || true"

                try {
                    cleanWs()
                } catch (err) {
                    echo "Impossible de nettoyer le workspace : ${err.message}"
                }
            }
        }
    }
}
