FROM eclipse-temurin:17-jre
COPY ./target/veterinaria-0.0.1-SNAPSHOT.jar /app/veterinaria.jar
EXPOSE 8080
CMD ["java", "-jar", "/app/veterinaria.jar"]