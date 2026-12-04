def call(Map config = [:]) {

    def key = config.key
    def name = config.name ?: key
    def version = config.version ?: '1.0.0'

    if (!key) {
        error "SonarQube requires a project key!"
    }

    def scannerHome = tool 'sonar-scanner'

    withSonarQubeEnv(
        credentialsId: 'SONARQUBE-TOKEN',
        installationName: 'sonar-scanner'
    ) {
        sh """
            ${scannerHome}/bin/sonar-scanner \
            -Dsonar.projectKey=${key} \
            -Dsonar.projectName="${name}" \
            -Dsonar.projectVersion=${version}
        """
    }
}