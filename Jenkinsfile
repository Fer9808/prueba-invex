// Declarative pipeline equivalent to the GitHub Actions workflow.
// Requirements: Docker available on the agent and the "Docker Pipeline" plugin.
pipeline {
    agent any

    options {
        timestamps()
        disableConcurrentBuilds()
        buildDiscarder(logRotator(numToKeepStr: '20'))
        timeout(time: 30, unit: 'MINUTES')
    }

    environment {
        IMAGE = "employee-service:${env.BUILD_NUMBER}"
        TRIVY = 'aquasec/trivy:0.58.1'
    }

    stages {
        stage('Secrets scan') {
            steps {
                sh 'docker run --rm -v "$WORKSPACE":/repo zricethezav/gitleaks:v8.21.2 detect --source /repo --config /repo/.gitleaks.toml --redact --no-banner'
            }
        }

        stage('Build, tests, SAST and SBOM') {
            agent {
                docker {
                    image 'maven:3.9-eclipse-temurin-17'
                    args '-v employee-service-m2:/root/.m2'
                    reuseNode true
                }
            }
            steps {
                sh 'mvn -B -Psast verify'
            }
            post {
                always {
                    junit 'target/surefire-reports/*.xml'
                    archiveArtifacts artifacts: 'target/bom.json, target/spotbugsXml.xml, target/site/jacoco/**', allowEmptyArchive: true
                }
            }
        }

        stage('Dependency scan') {
            steps {
                sh 'docker run --rm -v "$WORKSPACE":/src $TRIVY sbom --exit-code 1 --severity HIGH,CRITICAL --ignorefile /src/.trivyignore.yaml /src/target/bom.json'
            }
        }

        stage('Dockerfile lint and IaC scan') {
            steps {
                sh 'docker run --rm -i -v "$WORKSPACE/.hadolint.yaml":/.config/hadolint.yaml hadolint/hadolint:v2.12.0 < Dockerfile'
                sh 'docker run --rm -v "$WORKSPACE":/src $TRIVY config --exit-code 1 --severity HIGH,CRITICAL /src'
            }
        }

        stage('Build and scan image') {
            steps {
                sh 'docker build -t $IMAGE .'
                sh 'docker run --rm -v /var/run/docker.sock:/var/run/docker.sock -v "$WORKSPACE":/src $TRIVY image --exit-code 1 --severity HIGH,CRITICAL --ignore-unfixed --ignorefile /src/.trivyignore.yaml $IMAGE'
            }
        }

        stage('Deploy') {
            when { branch 'main' }
            steps {
                echo 'Push the scanned image to the registry and deploy (environment specific).'
            }
        }
    }

    post {
        always {
            sh 'docker image rm -f $IMAGE || true'
        }
    }
}
