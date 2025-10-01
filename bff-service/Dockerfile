# Usar imagen base con Java 17
FROM eclipse-temurin:17-jdk-alpine
WORKDIR /app
COPY target/bff-service-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8080
# Comando para ejecutar
ENTRYPOINT ["java", "-jar", "app.jar"]
