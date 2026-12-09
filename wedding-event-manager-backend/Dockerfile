
# Stage 1: Build JAR with JDK 25
FROM maven:3.9-eclipse-temurin-25 AS build
WORKDIR /app

COPY pom.xml .
COPY .mvn .mvn
COPY mvnw .
RUN chmod +x mvnw 2>/dev/null || true

# Offline/cached dependency resolution
RUN ./mvnw dependency:go-offline -B || mvn dependency:go-offline -B

COPY src ./src
RUN ./mvnw clean package -DskipTests -B || mvn clean package -DskipTests -B

# Stage 2: Run JAR with Temurin JRE 25
FROM eclipse-temurin:25-jre
WORKDIR /app

COPY --from=build /app/target/*.jar app.jar

# Render assigns dynamic PORT (fallback 8181 in application.properties)
EXPOSE 8181

ENTRYPOINT ["java", "-jar", "app.jar"]
