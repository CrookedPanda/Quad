FROM eclipse-temurin:25 AS build
LABEL authors="anuwat"

# Set the working directory in the container
WORKDIR /app

# Copy Maven wrapper and POM to resolve dependencies
COPY .mvn/ .mvn
COPY mvnw pom.xml ./

# Ensure Maven wrapper script is executable
RUN chmod +x ./mvnw

# Resolve dependencies (download and cache them)
RUN ./mvnw dependency:resolve

# Copy the application source code
COPY src ./src


RUN ./mvnw package -DskipTests

FROM eclipse-temurin:25-jre-jammy
WORKDIR /app

COPY --from=build /app/target/*.jar assignment.jar
ENTRYPOINT ["java", "-jar", "/app/assignment.jar"]