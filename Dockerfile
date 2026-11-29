# ==========================================
# Stage 1: Build React (Vite) Frontend
# ==========================================
FROM node:22-alpine AS frontend-builder
WORKDIR /app/frontend

COPY frontend/package*.json ./
RUN npm ci

COPY frontend/ ./
# Building without frontend/.env sets API_BASE_URL="" (same-origin relative URLs)
RUN npm run build


# ==========================================
# Stage 2: Bundle Frontend into Spring Boot JAR
# ==========================================
FROM maven:3.9.9-eclipse-temurin-21 AS backend-builder
WORKDIR /app/backend

COPY ai-agent-backend/pom.xml ./
RUN mvn dependency:go-offline -B

COPY ai-agent-backend/src ./src
# Copy compiled React files into Spring Boot's static resources folder
COPY --from=frontend-builder /app/frontend/dist ./src/main/resources/static

RUN mvn clean package -DskipTests -B


# ==========================================
# Stage 3: Lightweight Production Runtime
# ==========================================
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

COPY --from=backend-builder /app/backend/target/*.jar app.jar

EXPOSE 8081

# Use IPv4 stack and dynamically bind to Render's PORT environment variable
ENTRYPOINT ["sh", "-c", "java -Djava.net.preferIPv4Stack=true -Dserver.port=${PORT:-8081} -jar app.jar"]
