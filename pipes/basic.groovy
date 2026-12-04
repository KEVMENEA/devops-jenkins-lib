@Library('jenkins-shared-library') _

pipeline {
    agent any

    environment {
        TAG = "v1.0.${env.BUILD_NUMBER}"
        IMG_NAME = 'jenkins-g12-reactjs'
        DH_USER = 'kevmenea'
        FULL_IMG = "${DH_USER}/${IMG_NAME}:${TAG}"
    }

    stages {

        stage('Checkout') {
            steps {
                git 'https://github.com/KEVMENEA/reactjs-devop8-template'
            }
        }

        stage('Scan with SonarQube') {
            steps {
                script {
                    sonarScanV2(
                        key: 'react-project',
                        name: 'ReactProject',
                        version: '1.0.0'
                    )
                }
            }
        }

        stage('Wait for QualityGate') {
            steps {
                timeout(time: 10, unit: 'MINUTES') {
                    script {
                        def qg = waitForQualityGate()

                        if (qg.status != 'OK') {
                            echo 'Quality Gate is Failed !!'
                            currentBuild.result = 'FAILURE'

                            error('Quality Gate Failed cannot proceed')
                        } else {
                            echo 'Quality Gate is Passed !'
                        }
                    }
                }
            }
        }

        stage('Build') {
            steps {
                sh '''
                    ls -lrt

                    docker build \
                        -t "$FULL_IMG" \
                        -f prod.Dockerfile .
                '''
            }
        }

        stage('Push') {
            steps {
                withCredentials([
                    usernamePassword(
                        credentialsId: 'DH_CREDIT',
                        passwordVariable: 'PASSWORD',
                        usernameVariable: 'USERNAME'
                    )
                ]) {
                    sh '''
                        set +x

                        echo "$PASSWORD" | docker login \
                            -u "$USERNAME" \
                            --password-stdin

                        docker push "$FULL_IMG"
                    '''
                }
            }
        }
    }
}