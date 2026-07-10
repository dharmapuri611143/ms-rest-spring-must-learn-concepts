FROM eclipse-temurin:17-jre
WORKDIR /app
COPY target/core-processor-adapter-service-1.0.0.jar app.jar
EXPOSE 8082
ENTRYPOINT ["java","-XX:MaxRAMPercentage=75","-jar","app.jar"]
