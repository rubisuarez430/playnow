# PlayNow - Back-end

Back-end de PlayNow hecho con **Java 17 y Spring Boot**. Esta primera versión contiene el servicio web
de registro e inicio de sesión (evidencia GA7-220501096-AA5-EV01).
Recibe un usuario y una contraseña: si la autenticación es correcta responde
**"Autenticación satisfactoria"** y, si no, **"Error en la autenticación"**.

## Requisitos

- Java JDK 17
- VS Code con *Extension Pack for Java*, IntelliJ IDEA o Maven 3.9+

## Ejecutar

**Con VS Code** (extensión *Extension Pack for Java*) **o IntelliJ:** abrir la carpeta `backend`, esperar a que carguen
las dependencias y ejecutar la clase
`PlayNowBackendApplication`.

**Con Maven:**

```bash
mvn spring-boot:run
```

La API queda disponible en `http://localhost:8080`.

## Endpoints

| Método | Ruta | Descripción |
|---|---|---|
| POST | `/api/auth/registro` | Registra un usuario nuevo |
| POST | `/api/auth/login` | Inicia sesión con usuario y contraseña |

Cuerpo de las dos peticiones (JSON):

```json
{ "usuario": "rubi", "contrasena": "123456" }
```

Ver el detalle de respuestas en [ENDPOINTS.md](ENDPOINTS.md).

## Estructura

| Paquete | Contenido |
|---|---|
| `controlador` | Recibe las peticiones HTTP (`AutenticacionControlador`) |
| `servicio` | Lógica de registro y autenticación |
| `repositorio` | Guarda los usuarios en memoria |
| `modelo` | Clase `Usuario` |
| `dto` | Datos de entrada (`CredencialesDto`) y salida (`RespuestaDto`) |
| `excepcion` | Errores personalizados y su manejo |
| `configuracion` | Cifrado de contraseñas con BCrypt |

Las contraseñas se guardan cifradas con BCrypt. Los usuarios se guardan en memoria,
así que se borran al detener la aplicación.
