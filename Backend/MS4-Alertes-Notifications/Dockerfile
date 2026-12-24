FROM eclipse-temurin:17
WORKDIR /app
EXPOSE 8084
COPY target/*.jar ms4.jar
ENTRYPOINT ["java", "-jar", "ms4.jar"]