
FROM eclipse-temurin:17-jdk-jammy
VOLUME /tmp
COPY target/spring-keycloak-demo-1.0.0.jar app.jar
ENTRYPOINT ["java", "-jar", "/app.jar"]
