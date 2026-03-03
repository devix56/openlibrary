# -------- Stage 1: Build --------
FROM maven:3.9.6-eclipse-temurin-21 AS builder
WORKDIR /app

# Copy Maven wrapper and parent pom
COPY .mvn .mvn
COPY mvnw pom.xml ./

# Copy openapispec
COPY openlibrary-api.yml ./

# Copy required modules
COPY openlibrary-core openlibrary-core
COPY openlibrary-userservice openlibrary-userservice
COPY openlibrary-loanservice openlibrary-loanservice
COPY openlibrary-common openlibrary-common
COPY openlibrary-bookservice openlibrary-bookservice
COPY openlibrary-testing openlibrary-testing

# Build only the bookservice (and required modules)
RUN ./mvnw -pl openlibrary-userservice -am package -DskipTests

# -------- Stage 2: Runtime --------
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

COPY --from=builder \
  /app/openlibrary-userservice/target/*.jar \
  application.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "application.jar"]