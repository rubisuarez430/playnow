# =============================================================
# PlayNow - Integrated application image
# React front-end + Spring Boot back-end on a single server
# =============================================================

# ---------- Stage 1: build the front-end (React + Vite) ----------
FROM node:20-alpine AS frontend
WORKDIR /frontend
COPY frontend/package*.json ./
RUN npm ci
COPY frontend/ ./
RUN npm run build

# ---------- Stage 2: build the back-end and run the unit tests ----------
FROM maven:3.9-eclipse-temurin-17 AS backend
WORKDIR /backend
COPY backend/pom.xml ./
RUN mvn -B -q dependency:go-offline
COPY backend/src ./src
# The compiled front-end is packaged inside the JAR, under /app/
COPY --from=frontend /frontend/dist ./src/main/resources/static/app
RUN mvn -B package

# ---------- Stage 3: lightweight runtime image ----------
FROM eclipse-temurin:17-jre
WORKDIR /app
ENV TZ=America/Bogota
COPY --from=backend /backend/target/playnow-backend.jar app.jar
EXPOSE 8082
ENTRYPOINT ["java", "-Xmx300m", "-Duser.timezone=America/Bogota", "-jar", "app.jar"]
