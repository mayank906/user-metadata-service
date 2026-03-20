FROM openjdk:17-jdk-slim
COPY target/user-metadata-service.jar app.jar
ENTRYPOINT ["java","-jar","/app.jar"]