@Library('Shared') _
pipeline {
    agent { label 'Node' }
    environment { SONAR_HOME = tool "Sonar" }
    parameters {
        string(name: 'FRONTEND_DOCKER_TAG', defaultValue: 'test-v1')
        string(name: 'BACKEND_DOCKER_TAG', defaultValue: 'test-v1')
        booleanParam(name: 'RUN_OWASP', defaultValue: false)
    }
    stages {
        stage('Checkout') {
            steps { script {
                cleanWs()
                code_checkout("https://github.com/piyushTulsani/Wanderlust-Mega-Project.git", "main")
            } }
        }
        stage('Trivy') { steps { script { trivy_scan() } } }
        stage('OWASP') {
            when { expression { params.RUN_OWASP } }
            steps { script { owasp_dependency() } }
        }
        stage('Sonar Analysis') {
            steps { script { sonarqube_analysis("Sonar", "wanderlust", "wanderlust") } }
        }
        stage('Quality Gate') { steps { script { sonarqube_code_quality() } } }
        stage('Docker Build') {
            steps { script {
                dir('backend') { docker_build("wanderlust-backend-beta", params.BACKEND_DOCKER_TAG, "piyushnew123") }
                dir('frontend') { docker_build("wanderlust-frontend-beta", params.FRONTEND_DOCKER_TAG, "piyushnew123") }
            } }
        }
        stage('Docker Push') {
            steps { script {
                docker_push("wanderlust-backend-beta", params.BACKEND_DOCKER_TAG, "piyushnew123")
                docker_push("wanderlust-frontend-beta", params.FRONTEND_DOCKER_TAG, "piyushnew123")
            } }
        }
    }
    post {
        success {
            build job: 'Wanderlust-CD', parameters: [
                string(name: 'FRONTEND_DOCKER_TAG', value: params.FRONTEND_DOCKER_TAG),
                string(name: 'BACKEND_DOCKER_TAG', value: params.BACKEND_DOCKER_TAG)
            ]
        }
    }
}
