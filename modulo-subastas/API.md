# PlayNow - Documentación de los servicios web (API REST)

API de PlayNow, plataforma web de subastas. Está hecha con **Spring Boot 3.3.5**,
**Spring Data JPA** y **PostgreSQL**.

- **URL base:** `http://localhost:8082` en local, o la URL pública del servidor en producción
- **Formato:** JSON (`Content-Type: application/json`)
- **Fechas:** formato ISO, por ejemplo `2026-12-06T10:00:00`
- **Valores de dinero:** en pesos colombianos, sin puntos de miles (ej. `850000`)

## Resumen de servicios

| # | Método | Ruta | Descripción |
|---|---|---|---|
| 1 | POST | `/api/auth/registro` | Registra un cliente nuevo |
| 2 | POST | `/api/auth/login` | Inicia sesión |
| 3 | GET | `/api/usuarios` | Lista los usuarios |
| 4 | GET | `/api/usuarios/{id}` | Consulta un usuario |
| 5 | GET | `/api/usuarios/{id}/notificaciones` | Notificaciones de un usuario |
| 6 | PATCH | `/api/notificaciones/{id}/leida` | Marca una notificación como leída |
| 7 | GET | `/api/productos?buscar=` | Lista o busca productos |
| 8 | GET | `/api/productos/{id}` | Consulta un producto |
| 9 | POST | `/api/productos` | Publica un producto |
| 10 | PUT | `/api/productos/{id}` | Actualiza un producto |
| 11 | DELETE | `/api/productos/{id}` | Elimina un producto |
| 12 | GET | `/api/subastas?estado=&buscar=` | Lista subastas activas o finalizadas |
| 13 | GET | `/api/subastas/{id}` | Consulta una subasta |
| 14 | POST | `/api/subastas` | Crea una subasta |
| 15 | GET | `/api/subastas/{id}/pujas` | Historial de pujas |
| 16 | POST | `/api/subastas/{id}/pujas` | Registra una puja |
| 17 | PUT | `/api/usuarios/{id}` | Actualiza nombres y apellidos |
| 18 | PATCH | `/api/usuarios/{id}/bloqueo` | Bloquea o desbloquea a un cliente (administrador) |
| 19 | PATCH | `/api/usuarios/{id}/notificaciones/leidas` | Marca todas las notificaciones como leídas |
| 20 | GET | `/api/usuarios/{id}/sugerencias` | Productos recomendados para el usuario |
| 21 | POST | `/api/subastas/{id}/cerrar` | Cierra una subasta y declara el ganador (administrador) |
| 22 | GET | `/api/pujas` | Lista todas las pujas |
| 23 | GET | `/api/salud` | Estado de la API |

## Formato de los errores
Todos los errores responden con el mismo formato:
```json
{
  "fecha": "2026-12-05T20:15:30",
  "estado": 400,
  "error": "Bad Request",
  "mensaje": "Los datos enviados no son válidos.",
  "campos": { "precioInicial": "El precio inicial mínimo es $1.000." }
}
```

| Código | Cuándo ocurre |
|---|---|
| 200 OK | Consulta o actualización correcta |
| 201 Created | Registro creado (usuario, producto, subasta o puja) |
| 204 No Content | Producto eliminado |
| 400 Bad Request | Datos inválidos, JSON mal escrito o regla de negocio no cumplida |
| 401 Unauthorized | Correo o contraseña incorrectos |
| 403 Forbidden | Usuario bloqueado |
| 404 Not Found | El usuario, producto, subasta o notificación no existe |
| 409 Conflict | El correo ya está registrado |

---

## 1. Autenticación

### 1.1 POST `/api/auth/registro`
Registra un cliente nuevo. La contraseña se guarda cifrada con BCrypt.

**Cuerpo:**
```json
{
  "nombres": "Rubi",
  "apellidos": "Suarez",
  "correo": "rubi@correo.com",
  "contrasena": "Clave2026",
  "fechaNacimiento": "2001-05-20"
}
```
**Validaciones:** nombres y apellidos de 2 a 100 caracteres, solo letras y espacios; correo con formato válido y único; contraseña de 8 a 64 caracteres con al menos una letra y un número; fecha de nacimiento pasada y edad mínima de 18 años.

**Respuestas:** `201` con el usuario creado (sin la contraseña) · `400` datos inválidos · `409` correo ya registrado.
```json
{
  "idUsuario": 5, "nombres": "Rubi", "apellidos": "Suarez", "correo": "rubi@correo.com",
  "fechaNacimiento": "2001-05-20", "rol": "cliente", "bloqueado": false,
  "fechaRegistro": "2026-12-05T20:10:00"
}
```

### 1.2 POST `/api/auth/login`
Valida el correo y la contraseña.

**Cuerpo:**
```json
{ "correo": "rubi@correo.com", "contrasena": "Clave2026" }
```
**Respuestas:** `200` → `{ "exito": true, "mensaje": "Autenticación satisfactoria", "usuario": { ... } }` · `400` campos vacíos · `401` "Correo o contraseña incorrectos." · `403` usuario bloqueado.

---

## 2. Usuarios y notificaciones

### 2.1 GET `/api/usuarios`
Lista todos los usuarios. **Respuesta:** `200` con una lista de usuarios.

### 2.2 GET `/api/usuarios/{id}`
Consulta un usuario por su id. **Respuestas:** `200` · `404` si no existe · `400` si el id no es un número.

### 2.3 GET `/api/usuarios/{id}/notificaciones`
Lista las notificaciones del usuario, de la más reciente a la más antigua. Se crean solas cuando
superan la puja del usuario ("Puja superada") o cuando gana una subasta ("Subasta ganada").

**Respuesta `200`:**
```json
[ { "idNotificacion": 1, "idUsuario": 3, "tipo": "Puja superada",
    "mensaje": "Tu puja en Bicicleta de montana fue superada.",
    "fechaHora": "2026-12-05T19:00:00", "leida": false } ]
```
`404` si el usuario no existe.

### 2.4 PATCH `/api/notificaciones/{id}/leida`
Marca la notificación como leída. **Respuestas:** `200` con la notificación (`"leida": true`) · `404` si no existe.

---

## 3. Productos

### 3.1 GET `/api/productos?buscar=texto`
Lista los productos del más reciente al más antiguo. El parámetro `buscar` es opcional y filtra por nombre.
**Respuesta `200`:**
```json
[ { "idProducto": 1, "nombre": "Bicicleta de montana", "descripcion": "...",
    "precioInicial": 850000.00, "imagenUrl": "https://...",
    "vendedor": { "idUsuario": 2, "nombreCompleto": "Andres Rojas" },
    "fechaPublicacion": "2026-12-01T08:00:00" } ]
```

### 3.2 GET `/api/productos/{id}`
**Respuestas:** `200` con el producto · `404` si no existe.

### 3.3 POST `/api/productos`
Publica un producto.

**Cuerpo:**
```json
{
  "nombre": "Guitarra acustica",
  "descripcion": "Guitarra con cuerdas nuevas y estuche.",
  "precioInicial": 450000,
  "imagenUrl": "https://playnow.local/img/guitarra.jpg",
  "idVendedor": 3
}
```
**Validaciones:** nombre de 3 a 150 caracteres (solo letras, números, espacios y `. , - ( ) / #`); descripción de 10 a 1000 caracteres, sin `< > { }`; precio entre 1.000 y 99.999.999 con máximo 2 decimales; URL opcional que empiece por `http://` o `https://`; categoría opcional (`deportes`, `tecnologia`, `coleccion`, `hogar`, `moda`, `arte` u `otros`); vendedor existente y no bloqueado.

**Respuestas:** `201` con el producto creado · `400` datos inválidos.

### 3.4 PUT `/api/productos/{id}`
Actualiza un producto. Usa el mismo cuerpo y las mismas validaciones del POST.
No se puede cambiar el precio inicial si el producto tiene una subasta activa.

**Respuestas:** `200` · `400` · `404`.

### 3.5 DELETE `/api/productos/{id}`
Elimina un producto. **Respuestas:** `204` sin cuerpo · `400` si tiene una subasta activa · `404` si no existe.

---

## 4. Subastas y pujas

### 4.1 GET `/api/subastas?estado=activa&buscar=texto`
Lista las subastas. `estado` puede ser `activa` (valor por defecto), `finalizada` o `todas`; `buscar` filtra por el nombre del producto.

**Respuesta `200`:**
```json
[ { "idSubasta": 1, "producto": { ... }, "fechaInicio": "2026-12-01T08:00:00",
    "fechaFin": "2026-12-10T20:00:00", "incrementoMinimo": 20000.00,
    "precioActual": 890000.00, "pujaMinima": 910000.00, "estado": "activa",
    "abierta": true, "ganador": null } ]
```
`400` si el estado no es válido.

### 4.2 GET `/api/subastas/{id}`
**Respuestas:** `200` con la subasta · `404` si no existe.

### 4.3 POST `/api/subastas`
Crea una subasta. El precio actual empieza en el precio inicial del producto.

**Cuerpo:**
```json
{
  "idProducto": 2,
  "fechaInicio": "2026-12-06T10:00:00",
  "fechaFin": "2026-12-13T20:00:00",
  "incrementoMinimo": 50000
}
```
**Validaciones:** el producto debe existir y no tener otra subasta activa; el inicio no puede estar en el pasado ni a más de 60 días; el cierre debe ser posterior al inicio; la duración va de 1 hora a 30 días; el incremento va de 1.000 a 10.000.000.

**Respuestas:** `201` con la subasta creada · `400` datos inválidos o regla no cumplida.

### 4.4 GET `/api/subastas/{id}/pujas`
Historial de pujas, de la más alta a la más baja. **Respuestas:** `200` · `404` si la subasta no existe.

### 4.5 POST `/api/subastas/{id}/pujas`
Registra una puja y actualiza el precio actual de la subasta. Si había otra puja más alta antes,
se envía una notificación "Puja superada" a ese usuario.

**Cuerpo:**
```json
{ "idUsuario": 3, "monto": 910000 }
```
**Validaciones:** la subasta debe estar abierta; solo pujan clientes no bloqueados; el vendedor no puede pujar por su propio producto; un usuario no puede superar su propia puja; el monto debe ser igual o mayor al precio actual más el incremento mínimo.

**Respuestas:** `201` con la puja · `400` regla no cumplida · `404` si la subasta no existe.
```json
{ "idPuja": 5, "idSubasta": 1, "usuario": { "idUsuario": 3, "nombreCompleto": "Camila Vargas" },
  "monto": 910000, "fechaHora": "2026-12-05T20:20:00" }
```

---

## 5. Servicios agregados en la integración con el front-end

| Servicio | Cuerpo | Respuestas |
|---|---|---|
| `PUT /api/usuarios/{id}` | `{ "nombres": "Rubi", "apellidos": "Suarez" }` | 200 usuario actualizado · 400 · 404 |
| `PATCH /api/usuarios/{id}/bloqueo` | — | 200 usuario con el estado nuevo · 400 si es administrador · 404 |
| `PATCH /api/usuarios/{id}/notificaciones/leidas` | — | 200 `{ "actualizadas": 2 }` · 404 |
| `GET /api/usuarios/{id}/sugerencias` | — | 200 lista `{ idSugerencia, idUsuario, idProducto, motivo }` · 404 |
| `POST /api/subastas/{id}/cerrar` | — | 200 subasta finalizada con su ganador · 400 si ya estaba finalizada · 404 |
| `GET /api/pujas` | — | 200 lista de pujas, de la más reciente a la más antigua |
| `GET /api/salud` | — | 200 `{ "estado": "en linea", ... }` |

Al registrar una puja se notifica al usuario superado ("Puja superada") y al vendedor ("Nueva puja").
Al finalizar una subasta se notifica al ganador ("Subasta ganada") y al vendedor ("Subasta finalizada").

## Proceso automático
Cada minuto, el sistema finaliza las subastas cuya fecha de cierre ya pasó, asigna como ganador
al usuario con la puja más alta y le envía la notificación "Subasta ganada".

## Usuarios de prueba
Después de ejecutar `bd/contrasenas_prueba.sql`, todos tienen la contraseña `123456`:
`laura.mendoza@correo.com` (admin), `andres.rojas@correo.com`, `camila.vargas@correo.com` y `diego.castro@correo.com` (clientes).
