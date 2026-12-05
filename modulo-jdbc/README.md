# PlayNow - Módulo de productos con JDBC

Módulo de gestión de productos de PlayNow (plataforma web de subastas).
Se conecta a la base de datos PostgreSQL `playnow` por medio de JDBC y permite
**insertar, consultar, actualizar y eliminar** productos de la tabla `producto`.

## Tecnologías
- Java 17
- Maven
- PostgreSQL 16 y driver JDBC `org.postgresql:postgresql`

## Estructura
```
src/main/java/com/playnow/jdbc/
├── conexion/ConexionBD.java       Abre la conexión JDBC (lee db.properties)
├── modelo/Producto.java           Clase que representa la tabla producto
├── dao/ProductoDao.java           Interfaz con las operaciones CRUD
├── dao/ProductoDaoJdbc.java       CRUD con PreparedStatement
└── vista/MenuProductos.java       Menú por consola (clase principal)
src/main/resources/db.properties   Datos de conexión
```

## Estándares de codificación
| Elemento | Estándar | Ejemplo |
|---|---|---|
| Paquetes | minúsculas | `com.playnow.jdbc.dao` |
| Clases e interfaces | PascalCase | `ProductoDaoJdbc`, `ConexionBD` |
| Métodos | camelCase, empiezan con verbo | `buscarPorId()`, `listarTodos()` |
| Variables y atributos | camelCase | `idProducto`, `precioInicial` |
| Constantes | MAYÚSCULAS con guion bajo | `SQL_INSERTAR` |

## Cómo ejecutarlo
1. Crear la base `playnow` en PostgreSQL y ejecutar el script `database/playnow_postgres.sql` del repositorio.
2. En `src/main/resources/db.properties` poner la contraseña del usuario `postgres`.
3. Abrir la carpeta en Visual Studio Code y ejecutar `MenuProductos.java` (Run).
