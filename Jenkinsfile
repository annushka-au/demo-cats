pipeline {
    agent any

    environment {
        // A plain `java -jar jenkins.war` process doesn't inherit your login
        // shell's PATH, so npm/node (installed via Homebrew) and docker
        // wouldn't otherwise be found.
        PATH = "/opt/homebrew/bin:/usr/local/bin:${env.PATH}"
    }

    stages {
        stage('Backend: build & unit tests') {
            steps {
                // No local Maven/JDK install required - same
                // maven:3.9-eclipse-temurin-21 image the Dockerfile itself
                // uses to build, just run here for `mvn test` instead of
                // `package`, so these are the same 5 Mockito unit tests
                // from src/test/java, not a full integration run.
                sh '''
                    docker run --rm \
                        -v "$WORKSPACE/backend:/app" -w /app \
                        maven:3.9-eclipse-temurin-21 \
                        mvn -B test
                '''
            }
            post {
                always {
                    junit 'backend/target/surefire-reports/*.xml'
                }
            }
        }

        stage('Frontend: type-check & build') {
            steps {
                dir('frontend') {
                    sh 'npm ci'
                    sh 'npm run build' // runs `tsc -b && vite build` - fails the stage on any type error
                }
            }
        }
    }

    post {
        success {
            echo 'Backend unit tests passed; frontend type-checked and built cleanly.'
        }
        failure {
            echo 'Pipeline failed - see the failed stage above for details.'
        }
    }
}
