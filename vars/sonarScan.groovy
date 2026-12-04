def call(String name, String key, String version) {
    script {
        def scannerHome = tool 'sonar-scanner'
        withSonarQubeEnv(
            credentialsId: 'SONARQUBE-TOKEN',
            installationName: 'sonar-scanner'
        ) {
            sh """
                ${scannerHome}/bin/sonar-scanner \
                -Dsonar.projectName="${name}" \
                -Dsonar.projectKey="${key}" \
                -Dsonar.projectVersion="${version}"
            """
        }
    }
}