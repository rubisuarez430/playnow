# =============================================================
# PlayNow - Imagen de la aplicacion integrada
# Front-end React + Back-end Spring Boot en un solo servidor
# =============================================================

# ---------- Etapa 1: compilar el front-end (React + Vite) ----------
FROM node:20-alpine AS frontend
WORKDIR /frontend
COPY frontend/package*.json ./
RUN npm ci
COPY frontend/ ./
RUN npm run build

# ---------- Etapa 2: compilar el back-end y ejecutar las pruebas ----------
FROM maven:3.9-eclipse-temurin-17 AS backend
WORKDIR /backend
COPY modulo-subastas/pom.xml ./
RUN mvn -B -q dependency:go-offline
COPY modulo-subastas/src ./src
# El front-end compilado se incluye en el JAR, en la ruta /app/
COPY --from=frontend /frontend/dist ./src/main/resources/static/app
RUN mvn -B package

# ---------- Etapa 3: imagen liviana para ejecutar ----------
FROM eclipse-temurin:17-jre
WORKDIR /app
ENV TZ=America/Bogota
COPY --from=backend /backend/target/playnow-backend.jar app.jar
EXPOSE 8082
ENTRYPOINT ["java", "-Xmx300m", "-Duser.timezone=America/Bogota", "-jar", "app.jar"]
