// Function used for checking project dependencies

def call(Map config = [:]) {

    // 1. Default configuration
    def projectName = config.name ?: 'Application'
    def scanPath = config.scanPath ?: '.'
    def reportDir = config.reportDir ?: 'dependency-check-report'

    def toolName = config.toolName ?: 'OWASP-Dependency-Check'
    def credentialsId = config.credentialsId ?: 'nvd-api-key'

    // 2. Scan exclusions
    def scanExcludes = config.scanExcludes ?: []

    def excludeArguments = scanExcludes.collect {
        "--exclude \"${it}\""
    }.join('\n')

    // 3. Start dependency scanning
    script {

        echo "Starting Dependency-Check for ${projectName}"

        sh """
            mkdir -p '${reportDir}'
        """

        // 4. Execute OWASP Dependency-Check
        dependencyCheck(
            nvdCredentialsId: credentialsId,
            odcInstallation: toolName,
            additionalArguments: """
                --project "${projectName}"
                --scan "${scanPath}"
                --out "${reportDir}"
                --format XML
                --format HTML
                --prettyPrint
                --disableYarnAudit
                ${excludeArguments}
            """
        )

        // 5. Publish vulnerability results
        dependencyCheckPublisher(
            pattern: "${reportDir}/dependency-check-report.xml",
            stopBuild: false
        )

        // 6. Archive reports
        archiveArtifacts(
            artifacts: "${reportDir}/*",
            allowEmptyArchive: false
        )

        echo 'Dependency-Check completed!'
    }
}