# Dockerfile voor de cloud (Render): bouwt en start de Spring Boot applicatie zelf.
# (De database lokaal starten gebeurt met src/main/docker/docker-compose.yml.)

# Stap 1: de applicatie bouwen met Maven
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn -q -DskipTests package

# Stap 2: enkel de jar in een kleine Java-image zetten
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
# Render geeft de poort mee via de variabele PORT; -Xmx beperkt het geheugen voor het gratis plan
CMD ["sh", "-c", "java -Xmx300m -jar app.jar --server.port=${PORT:-8080}"]
