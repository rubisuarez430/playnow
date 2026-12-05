# Endpoints de la API de registro e inicio de sesión

URL base: `http://localhost:8080`

## 1. Registrar usuario

`POST /api/auth/registro`

Cuerpo:

```json
{ "usuario": "rubi", "contrasena": "123456" }
```

| Caso | Código | Respuesta |
|---|---|---|
| Registro correcto | 201 Created | `{ "exito": true, "mensaje": "Usuario registrado correctamente" }` |
| Usuario ya existe | 409 Conflict | `{ "exito": false, "mensaje": "El usuario 'rubi' ya está registrado" }` |
| Datos inválidos (vacíos o cortos) | 400 Bad Request | `{ "exito": false, "mensaje": "La contraseña debe tener entre 6 y 100 caracteres" }` |

## 2. Iniciar sesión

`POST /api/auth/login`

Cuerpo:

```json
{ "usuario": "rubi", "contrasena": "123456" }
```

| Caso | Código | Respuesta |
|---|---|---|
| Usuario y contraseña correctos | 200 OK | `{ "exito": true, "mensaje": "Autenticación satisfactoria" }` |
| Contraseña incorrecta o usuario no existe | 401 Unauthorized | `{ "exito": false, "mensaje": "Error en la autenticación" }` |
| Datos inválidos | 400 Bad Request | `{ "exito": false, "mensaje": "El usuario es obligatorio" }` |
