FROM eclipse-temurin:17-jr

WORKDIR /app

COPY target/echoinkcontainer.jar app.jar

EXPOSE 8080

CMD ["java", "-jar", "app.jar"]