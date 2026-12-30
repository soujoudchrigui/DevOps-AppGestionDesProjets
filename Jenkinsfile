pipeline {
    agent any

    parameters {
        string(name: 'DOCKERHUB_USER', defaultValue: 'soujouchrigui', description: 'Nom d utilisateur Docker Hub (ou prefixe nomprenom_classe)')
        string(name: 'BACKEND_IMAGE', defaultValue: 'appgestion-backend', description: 'Nom de l image Docker backend (ex: nomprenom_classe_appgestion-backend)')
        string(name: 'FRONTEND_IMAGE', defaultValue: 'appgestion-frontend', description: 'Nom de l image Docker frontend (ex: nomprenom_classe_appgestion-frontend)')
        string(name: 'SONAR_SERVER', defaultValue: 'SonarQube', description: 'Nom du serveur SonarQube configure dans Jenkins')
        booleanParam(name: 'RUN_SONAR', defaultValue: true, description: 'Executer l analyse qualite SonarQube')
        booleanParam(name: 'STRICT_QUALITY_GATE', defaultValue: false, description: 'Bloquer le pipeline si la Quality Gate echoue (necessite un webhook SonarQube -> Jenkins)')
        booleanParam(name: 'PUSH_DOCKER', defaultValue: true, description: 'Pousser les images vers Docker Hub')
        booleanParam(name: 'DEPLOY_K8S', defaultValue: true, description: 'Deployer sur Kubernetes (Minikube)')
    }

    environment {
        IMAGE_TAG = "${env.BUILD_NUMBER}"
        BACKEND_FULL_IMAGE = "${params.DOCKERHUB_USER}/${params.BACKEND_IMAGE}"
        FRONTEND_FULL_IMAGE = "${params.DOCKERHUB_USER}/${params.FRONTEND_IMAGE}"
    }

    options {
        timestamps()
        disableConcurrentBuilds()
        buildDiscarder(logRotator(numToKeepStr: '10'))
    }

    stages {
        stage('Checkout GitHub') {
            steps {
                retry(3) {
                    checkout scm
                }
            }
        }

        stage('Build & Test Backend (Maven)') {
            steps {
                dir('backend') {
                    sh 'chmod +x mvnw'
                    sh './mvnw clean verify -B'
                }
            }
            post {
                always {
                    junit allowEmptyResults: true, testResults: 'backend/target/surefire-reports/*.xml'
                    archiveArtifacts artifacts: 'backend/target/*.jar', allowEmptyArchive: true, fingerprint: true
                }
            }
        }

        stage('Build & Test Frontend (Angular)') {
            steps {
                dir('frontend') {
                    retry(3) {
                        sh 'npm ci'
                    }
                    sh 'npx ng test --watch=false'
                    sh 'npm run build'
                }
            }
        }

        stage('SonarQube Analysis') {
            when {
                expression { return params.RUN_SONAR }
            }
            steps {
                withSonarQubeEnv("${params.SONAR_SERVER}") {
                    dir('backend') {
                        sh './mvnw sonar:sonar -B'
                    }
                    dir('frontend') {
                        sh '''
                          if command -v sonar-scanner >/dev/null 2>&1; then
                            sonar-scanner
                          else
                            echo "sonar-scanner CLI non installe : analyse frontend ignoree."
                          fi
                        '''
                    }
                }
            }
        }

        stage('Quality Gate') {
            when {
                expression { return params.RUN_SONAR && params.STRICT_QUALITY_GATE }
            }
            steps {
                timeout(time: 5, unit: 'MINUTES') {
                    waitForQualityGate abortPipeline: true
                }
            }
        }

        stage('Build Docker Images') {
            steps {
                retry(3) {
                    sh "docker build -t ${BACKEND_FULL_IMAGE}:${IMAGE_TAG} -t ${BACKEND_FULL_IMAGE}:latest ./backend"
                    sh "docker build -t ${FRONTEND_FULL_IMAGE}:${IMAGE_TAG} -t ${FRONTEND_FULL_IMAGE}:latest ./frontend"
                }
            }
        }

        stage('Push to Docker Hub') {
            when {
                expression { return params.PUSH_DOCKER }
            }
            steps {
                withCredentials([usernamePassword(credentialsId: 'dockerhub-credentials', usernameVariable: 'DOCKER_USER', passwordVariable: 'DOCKER_PASS')]) {
                    retry(10) {
                        sh '''
                          sleep 15
                          echo "$DOCKER_PASS" | docker login -u "$DOCKER_USER" --password-stdin
                          docker push ${BACKEND_FULL_IMAGE}:${IMAGE_TAG}
                          docker push ${BACKEND_FULL_IMAGE}:latest
                          docker push ${FRONTEND_FULL_IMAGE}:${IMAGE_TAG}
                          docker push ${FRONTEND_FULL_IMAGE}:latest
                        '''
                    }
                }
            }
        }

        stage('Deploy to Kubernetes (Minikube)') {
            when {
                expression { return params.DEPLOY_K8S }
            }
            steps {
                sh '''
                  kubectl apply -f k8s/namespace.yaml
                  kubectl apply -f k8s/mysql/
                  kubectl apply -f k8s/backend/
                  kubectl apply -f k8s/frontend/
                  kubectl apply -f k8s/monitoring/

                  if [ "${PUSH_DOCKER}" = "true" ]; then
                    kubectl -n appgestion set image deployment/backend-deployment backend=${BACKEND_FULL_IMAGE}:${IMAGE_TAG}
                    kubectl -n appgestion set image deployment/frontend-deployment frontend=${FRONTEND_FULL_IMAGE}:${IMAGE_TAG}
                  fi

                  kubectl -n appgestion rollout status deployment/mysql-deployment --timeout=900s
                  kubectl -n appgestion rollout status deployment/backend-deployment --timeout=900s
                  kubectl -n appgestion rollout status deployment/frontend-deployment --timeout=900s
                  kubectl -n appgestion rollout status deployment/monitoring-deployment --timeout=900s
                '''
            }
        }
    }

    post {
        always {
            sh 'docker logout || true'
        }
        success {
            echo "Pipeline DevOps-AppGestionDesProjets termine avec succes (build #${BUILD_NUMBER})."
        }
        failure {
            echo "Echec du pipeline DevOps-AppGestionDesProjets (build #${BUILD_NUMBER})."
        }
    }
}
