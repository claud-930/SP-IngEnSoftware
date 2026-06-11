# Stage 1: Build the Angular Frontend
FROM node:18-alpine AS frontend-builder
WORKDIR /frontend
COPY workflow-frontend/package*.json ./
RUN npm install
COPY workflow-frontend/ ./
RUN npx ng build --configuration production

# Stage 2: Build the Spring Boot Backend with the Frontend assets
FROM maven:3.8.8-openjdk-17 AS backend-builder
WORKDIR /backend

# Copy the pom.xml and dependency list to cache dependencies
COPY workflow-backend/pom.xml ./
RUN mvn dependency:go-offline -B

# Copy the rest of the backend files
COPY workflow-backend/src ./src

# Create the static resources folder if it doesn't exist and copy Angular build files
RUN mkdir -p src/main/resources/static
COPY --from=frontend-builder /frontend/dist/workflow-frontend/browser/ src/main/resources/static/

# Package the Spring Boot JAR
RUN mvn clean package -DskipTests

# Stage 3: Run the application
FROM openjdk:17-jdk-slim
WORKDIR /app
COPY --from=backend-builder /backend/target/workflow-backend-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8080

# Environment variables defaults
ENV AWS_S3_ENABLED=true
ENV PORT=8080

ENTRYPOINT ["java", "-jar", "app.jar"]
