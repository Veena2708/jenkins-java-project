pipeline {
    agent any
    options {
        timestamps()
        disableConcurrentBuilds()
        timeout(time: 15, unit: 'MINUTES')
    }
    parameters {
        booleanParam(name: 'RUN_CONTAINER_SMOKE', defaultValue: false,
            description: 'Build a local Docker image and smoke-test it on a Docker-capable Linux agent.')
    }
    stages {
        stage('Build and test') {
            steps {
                sh 'mvn -B -ntp clean verify'
                sh 'test -s target/java-web-demo.war'
            }
        }
        stage('Container smoke test') {
            when { expression { params.RUN_CONTAINER_SMOKE } }
            steps {
                sh '''
                    set -eu
                    image="java-web-demo:ci-$(printf '%s' "$BUILD_TAG" | sha256sum | cut -c1-16)"
                    container=""
                    cleanup() {
                        if [ -n "$container" ]; then docker rm -f "$container" >/dev/null 2>&1 || true; fi
                        docker image rm "$image" >/dev/null 2>&1 || true
                    }
                    trap cleanup EXIT
                    docker build -t "$image" .
                    container="$(docker run -d -p 127.0.0.1::8080 "$image")"
                    address="$(docker port "$container" 8080/tcp | head -n 1)"
                    ready=false
                    for attempt in $(seq 1 60); do
                        if curl --silent --fail "http://$address/health.txt" | grep -qx ok; then
                            ready=true
                            break
                        fi
                        sleep 2
                    done
                    if [ "$ready" != true ]; then
                        docker logs "$container"
                        exit 1
                    fi
                    curl --fail --silent --show-error "http://$address/" | grep -q "Integer calculator"
                    curl --fail --silent --show-error -d "first=7&second=8&operation=multiply" \
                        "http://$address/calculator" | grep -q 'id="result">56<'
                    code="$(curl --silent --output /dev/null --write-out '%{http_code}' \
                        -d "first=x&second=8&operation=multiply" "http://$address/calculator")"
                    test "$code" = 400
                '''
            }
        }
    }
    post {
        always { junit testResults: 'target/surefire-reports/*.xml', allowEmptyResults: true }
        success { archiveArtifacts artifacts: 'target/java-web-demo.war', fingerprint: true }
    }
}
