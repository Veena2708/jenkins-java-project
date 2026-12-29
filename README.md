# Java Web CI Demo — Maven & Jenkins

A small, original Java integer-calculator web demo for practising the CI build lifecycle: compile, test, package a WAR, and optionally build and smoke-test a local container.

This repository is a training project, not a production service. The original training repository included a branded login-page template (credited in the old markup to CodingNepal) and links to third-party assets. This version replaces that page with an original, credential-free calculator, retains the Java calculator's original operations, and does not use those assets.

## Features

- Add, subtract and multiply signed 32-bit integers through a simple web form.
- Validate server-side inputs and operations; reject invalid or overflowing results.
- Stateless Jakarta Servlet and JSP rendering, with no account, database or password collection.
- Maven unit tests and a WAR artifact.
- Declarative Jenkins pipeline with test-report publication and artifact archiving.
- Optional container build and local HTTP smoke test using Docker and Tomcat.

## Architecture

```text
Browser form  ->  CalculatorServlet  ->  Calculator (integer arithmetic)
                        |                   |
                        v                   v
                       JSP                JUnit tests

Git checkout  ->  Maven clean verify  ->  WAR
                        |                  |
                        v                  v
                  JUnit reports       Jenkins archive
                                           |
                                   Optional Docker build
                                    and local smoke test
```

## Requirements

- JDK 17+ (Maven targets Java 17, replacing the original Java 11 configuration)
- Maven 3.9+ with Maven Central access
- Tomcat 10.1 for Jakarta Servlet 6.0 deployment, or Docker for a local container run

## Build and run

```bash
mvn -B -ntp clean verify
```

The WAR is generated at `target/java-web-demo.war`. Deploy it to a local Tomcat 10.1 instance by copying the WAR into that instance's `webapps` directory, then open:

- `http://localhost:8080/java-web-demo/`

Do not use a Tomcat 9/Java EE container for this Jakarta Servlet version.

### Local container (optional)

```bash
docker build -t java-web-demo:local .
docker run --rm -p 127.0.0.1:8080:8080 java-web-demo:local
```

Open `http://localhost:8080/`. The image builds and tests the WAR in a Maven stage, then copies it into the Tomcat runtime. The base-image tags are version-family tags, not immutable digest pins.

Example smoke requests:

```bash
curl -f http://localhost:8080/health.txt
curl -f -d "first=7&second=8&operation=multiply" http://localhost:8080/calculator
```

The second request should render result 56. Invalid input returns HTTP 400.

## Jenkins setup

Create a Pipeline or Multibranch Pipeline job pointing to your own Git repository and set the script path to `Jenkinsfile`. Use a trusted Linux agent with Java 17+, Maven, Git and the Jenkins Pipeline and JUnit plugins available. To use optional container smoke tests, the agent must also have an available Docker daemon, network access for image/dependency downloads, and curl. Access to a Docker daemon is privileged; run trusted code on dedicated agents.

| Stage | Action |
| --- | --- |
| Checkout | Jenkins checks out the selected branch using its normal SCM configuration. |
| Build and test | `mvn -B -ntp clean verify`, then check that a nonempty WAR exists. |
| Container smoke test (optional) | Build an image and launch an ephemeral loopback-only container; verify health, a successful calculation and invalid-input status; clean up the container and local image tag. |
| Post-build | Publish JUnit reports and archive the WAR on success. |

The `RUN_CONTAINER_SMOKE` parameter is false by default. There is no automatic publishing, registry push, SSH deployment, Nexus server or infrastructure mutation. If you later need release deployment, configure your own authorized credentials and environment separately through Jenkins, not in this repository.

## Test strategy

```bash
mvn test
```

The JUnit suite covers all three operations, signed numbers, whitespace, invalid and missing inputs, unsupported operations and integer overflow. To check the calculator without downloading Maven dependencies:

```bash
mkdir -p target/smoke
javac --release 17 -d target/smoke src/main/java/in/javahome/myweb/controller/Calculator.java smoke/CalculatorSmoke.java
java -cp target/smoke CalculatorSmoke
```

This separate harness tests pure Java business logic only. It does not compile the servlet or exercise a live JSP container.

## Verification status and limitations

- The dependency-free calculator harness passed all 12 checks locally using the available Java 21 compiler module with Java 17 source/target flags (the environment lacked release-symbol files).
- POM and deployment descriptor were well-formed XML; the optional smoke-stage shell syntax passed a static syntax check.
- Full Maven/JUnit WAR build, servlet deployment, Docker image and Jenkins execution require the actual dependencies/tools. They have not been verified in the review environment.
- No production security, deployment or availability claim is made. Container runtime hardening, immutable base-image pins, vulnerability scanning and release management are future improvements.
