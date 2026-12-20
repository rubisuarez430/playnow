# =============================================================
# PlayNow - Integrated application image
# React front-end + Spring Boot back-end on a single server
# =============================================================

# ---------- Stage 1: build the front-end (React + Vite) ----------
FROM node:22-alpine AS frontend
WORKDIR /frontend
COPY frontend/package*.json ./
RUN npm ci
COPY frontend/ ./
RUN npm run build

# ---------- Stage 2: build the back-end and run the unit tests ----------
FROM maven:3.10.2-eclipse-temurin-27 AS backend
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
# The application runs with a user without administrator permissions
RUN groupadd --system playnow && useradd --system --gid playnow --no-create-home playnow
COPY --from=backend --chown=playnow:playnow /backend/target/playnow-backend.jar app.jar
USER playnow
EXPOSE 8082
ENTRYPOINT ["java", "-Xmx300m", "-Duser.timezone=America/Bogota", "-jar", "app.jar"]
