# PlayNow

Plataforma web de subastas en línea. Proyecto formativo del Tecnólogo en Análisis y Desarrollo de Software (SENA).

Los módulos están integrados: el front-end en React consume la API REST de Spring Boot, que guarda los datos en PostgreSQL. En producción, los dos se publican en un solo servidor.

## Estructura

| Carpeta / archivo | Contenido |
|---|---|
| `frontend/` | Aplicación web en React 18 + Vite (se publica en `/app/`) |
| `modulo-subastas/` | Back-end en Java 17 + Spring Boot: API REST (`/api/...`), páginas de administración con Thymeleaf y pruebas unitarias |
| `database/` | Scripts de la base de datos (PostgreSQL y MySQL) y modelo de MySQL Workbench |
| `Dockerfile` | Imagen que compila el front-end y el back-end y los une en un solo JAR |
| `render.yaml` | Despliegue en Render |
| `.github/workflows/ci.yml` | Integración continua: compila, ejecuta las pruebas y guarda los compilados |
| `backend/`, `modulo-jdbc/`, `modulo-servlets/` | Módulos de evidencias anteriores |

## Ejecutar en local

Requisitos: Java 17, Node.js 18+, PostgreSQL 16.

1. **Base de datos**
   ```bash
   psql -U postgres -c "CREATE DATABASE playnow ENCODING 'UTF8' TEMPLATE template0;"
   psql -U postgres -d playnow -f database/playnow_postgres.sql
   ```
2. **Back-end** (puerto 8082): poner la contraseña de PostgreSQL en `modulo-subastas/src/main/resources/application.properties` (o en la variable `DB_CONTRASENA`) y ejecutar `PlaynowSubastasApplication.java` desde VS Code.
3. **Front-end** (puerto 5173):
   ```bash
   cd frontend
   npm install
   npm run dev
   ```
   Se abre en `http://localhost:5173/app/` y consume la API en `http://localhost:8082`.

### Cuentas de prueba (contraseña `123456`)

| Rol | Correo |
|---|---|
| Administrador | laura.mendoza@correo.com |
| Cliente | andres.rojas@correo.com |
| Cliente | camila.vargas@correo.com |
| Cliente | diego.castro@correo.com |

## Variables de entorno del back-end

| Variable | Uso | Valor por defecto |
|---|---|---|
| `DB_URL` | URL JDBC de PostgreSQL | `jdbc:postgresql://localhost:5432/playnow` |
| `DB_USUARIO` | Usuario de la base de datos | `postgres` |
| `DB_CONTRASENA` | Contraseña de la base de datos | — |
| `PORT` | Puerto del servidor | `8082` |
| `FRONTEND_URL` | Orígenes permitidos por CORS (desarrollo) | `http://localhost:5173` |

## Pruebas unitarias

28 pruebas con JUnit 5 y Mockito sobre los servicios de usuarios, productos, subastas y notificaciones:

```bash
cd modulo-subastas
mvn test
```

También se ejecutan solas en GitHub Actions con cada `push`.

## Tecnologías

- Front-end: React 18, React Router 6, Vite 5
- Back-end: Java 17, Spring Boot 3.3 (Web, Data JPA, Validation, Thymeleaf), BCrypt
- Base de datos: PostgreSQL 16 (diseño en MySQL Workbench)
- Pruebas: JUnit 5, Mockito
- Despliegue: Docker, Render (aplicación) y Neon (PostgreSQL), GitHub Actions
