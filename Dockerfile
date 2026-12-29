FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn -B -ntp clean verify

FROM tomcat:10.1-jre17-temurin
RUN rm -rf /usr/local/tomcat/webapps/ROOT
COPY --from=build /app/target/java-web-demo.war /usr/local/tomcat/webapps/ROOT.war
EXPOSE 8080
