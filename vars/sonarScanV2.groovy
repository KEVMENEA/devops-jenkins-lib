// Filename: vars/sonarScanV2.groovy
def call(Map config = [:]) {
    def key = config.key
    def command = config.command

    if (!key || !command) {
        error "SonarQube requires 'key' and 'command' parameters to work!"
    }

    def scannerHome = tool 'sonar-scanner'
    withSonarQubeEnv(
        credentialsId: 'SONARQUBE-TOKEN',
        installationName: 'sonar-scanner'
    ) {
        sh "${scannerHome}/bin/${command}"
    }
}