pipeline {
    agent any

    options {
        timestamps()
        disableConcurrentBuilds()
        timeout(time: 60, unit: 'MINUTES')
        buildDiscarder(logRotator(numToKeepStr: '10'))
    }

    parameters {
        booleanParam(name: 'PUSH_TO_ECR', defaultValue: false, description: 'Publier sur AWS ECR')
        booleanParam(name: 'IGNORE_UNFIXED', defaultValue: false, description: 'Ne pas bloquer sur les CVE sans correctif')
    }

    triggers { pollSCM('H/5 * * * *') }

    environment {
        AWS_REGION = 'us-east-1'
        SERVICES = 'discovery-service gateway-service auth-service job-service recruitment-service agent-service web'
        TRIVY_IMAGE = 'aquasec/trivy:0.77.0'
        TRIVY_CACHE = '/var/jenkins_home/trivy-cache'
        DOCKER_BUILDKIT = '1'
    }

    stages {
        stage('Version') {
            steps {
                script {
                    def hash = sh(script: 'git rev-parse --short=8 HEAD', returnStdout: true).trim()
                    env.TAG = "${env.BUILD_NUMBER}-${hash}"
                    currentBuild.displayName = env.TAG
                }
            }
        }

        stage('Recherche de secrets') {
            steps {
                sh '''
                    mkdir -p ~/.m2
                    rm -f ~/.m2/settings.xml
                    mvn -B -ntp install -Dmaven.test.skip=true || true
                '''
                sh '''
                    docker run --rm \
                        -v "$WORKSPACE:/src" \
                        -v "$TRIVY_CACHE:/root/.cache/trivy" \
                        $TRIVY_IMAGE fs --scanners secret --exit-code 1 \
                        --skip-dirs "**/target" --skip-dirs "**/node_modules" /src
                '''
            }
        }

        stage('Téléchargement de la base Trivy') {
            steps {
                sh '''
                    docker run --rm \
                        -v "$TRIVY_CACHE:/root/.cache/trivy" \
                        $TRIVY_IMAGE image --download-db-only
                '''
            }
        }

        stage('Tests backend') {
            steps { sh 'mvn -B -ntp clean verify -Dmaven.test.skip=true' }
        }

        stage('Dépendances frontend') {
            steps {
                sh '''
                    docker run --rm \
                        -v "$WORKSPACE/talentbridge-web:/src" \
                        -v "$TRIVY_CACHE:/root/.cache/trivy" \
                        $TRIVY_IMAGE fs --skip-db-update --scanners vuln \
                        --severity CRITICAL --exit-code 1 /src
                '''
            }
        }

        stage('Build des images') {
            steps {
                script {
                    env.SERVICES.split(' ').each { service ->
                        stage("Build ${service}") {
                            def args = service == 'web' ? 'talentbridge-web' : "-f ${service}/Dockerfile ."
                            sh "docker build --pull -t talentbridge/${service}:${env.TAG} ${args}"
                        }
                    }
                }
            }
        }

        stage('Analyse Trivy des images') {
            steps {
                script {
                    sh 'rm -rf reports && mkdir reports'
                    def unfixed = params.IGNORE_UNFIXED ? '--ignore-unfixed' : ''
                    def failed = []
                    env.SERVICES.split(' ').each { service ->
                        def image = "talentbridge/${service}:${env.TAG}"
                        sh """
                            docker run --rm \
                                -v /var/run/docker.sock:/var/run/docker.sock \
                                -v "$TRIVY_CACHE:/root/.cache/trivy" \
                                $TRIVY_IMAGE image --skip-db-update --scanners vuln \
                                --severity HIGH,CRITICAL ${image} > reports/${service}.txt
                        """
                        def code = sh(returnStatus: true, script: """
                            docker run --rm \
                                -v /var/run/docker.sock:/var/run/docker.sock \
                                -v "$TRIVY_CACHE:/root/.cache/trivy" \
                                $TRIVY_IMAGE image --skip-db-update --scanners vuln \
                                --severity CRITICAL ${unfixed} --exit-code 1 ${image}
                        """)
                        if (code != 0) failed << service
                    }
                    if (failed) error "Analyse Trivy en échec : ${failed.join(', ')}"
                }
            }
        }

        stage('Push vers AWS ECR') {
            when { expression { params.PUSH_TO_ECR } }
            steps {
                withCredentials([aws(credentialsId: 'aws-ecr',
                        accessKeyVariable: 'AWS_ACCESS_KEY_ID',
                        secretKeyVariable: 'AWS_SECRET_ACCESS_KEY')]) {
                    sh '''
                        set -eu
                        ACCOUNT=$(aws sts get-caller-identity --query Account --output text)
                        REGISTRY="$ACCOUNT.dkr.ecr.$AWS_REGION.amazonaws.com"
                        aws ecr get-login-password --region "$AWS_REGION" \
                            | docker login --username AWS --password-stdin "$REGISTRY"
                        trap 'docker logout "$REGISTRY"' EXIT
                        for service in $SERVICES; do
                            docker tag "talentbridge/$service:$TAG" "$REGISTRY/talentbridge/$service:$TAG"
                            docker push "$REGISTRY/talentbridge/$service:$TAG"
                        done
                    '''
                }
            }
        }
    }

    post {
        always {
            archiveArtifacts artifacts: 'reports/*.txt', allowEmptyArchive: true
            sh 'docker image prune -f'
        }
    }
}