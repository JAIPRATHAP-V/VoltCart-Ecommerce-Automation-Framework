// Needs a Linux agent with JDK 17+, Maven and Chrome. Database tests skip unless db.url is passed.
pipeline {
    agent any
    stages {
        stage('Test') { steps { sh 'mvn -B clean test -Dbrowser=chrome -Dheadless=true' } }
    }
    post {
        always {
            junit allowEmptyResults: true, testResults: 'target/surefire-reports/**/*.xml'
            archiveArtifacts allowEmptyArchive: true, artifacts: 'target/surefire-reports/**, reports/**, screenshots/**'
        }
    }
}
