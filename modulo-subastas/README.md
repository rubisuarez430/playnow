# PlayNow - Módulo de productos, subastas y API REST (Spring Boot)

Módulo web de PlayNow, plataforma de subastas en línea. Está hecho con el framework
**Spring Boot** y se conecta a la base de datos **PostgreSQL** `playnow`.

## Servicios web (API REST)
Además de las páginas web, el proyecto publica 16 servicios web en `/api` (usuarios, autenticación,
productos, subastas, pujas y notificaciones). La documentación de cada servicio está en **[API.md](API.md)**.

## Tecnologías
- Java 17 y Maven
- Spring Boot 3.3.5: Spring MVC, Spring Data JPA, Bean Validation y Thymeleaf
- PostgreSQL 16
- HTML y CSS con diseño responsive (computador, tablet y celular)

## Historias de usuario que cubre
| Código | Historia de usuario |
|---|---|
| HU-01 | Como vendedor quiero publicar un producto para poder subastarlo. |
| HU-02 | Como usuario quiero consultar y buscar los productos publicados. |
| HU-03 | Como vendedor quiero editar o eliminar mis productos. |
| HU-04 | Como vendedor quiero crear una subasta con fecha de inicio, cierre e incremento mínimo. |
| HU-05 | Como cliente quiero ver las subastas activas y su detalle con el historial de pujas. |
| HU-06 | Como cliente quiero pujar en una subasta abierta. |

## Validaciones
- **Textos:** nombre de 3 a 150 caracteres; descripción de 10 a 1000.
- **Caracteres especiales:** el nombre solo acepta letras, números, espacios y `. , - ( ) / #`; la descripción no acepta `< > { }`.
- **Números:** precio inicial de $1.000 a $99.999.999 y máximo 2 decimales; no se aceptan letras.
- **URL:** debe empezar por `http://` o `https://`.
- **Fechas:** el inicio no puede estar en el pasado, el cierre debe ser posterior al inicio y la subasta dura entre 1 hora y 30 días.
- **Pujas:** la puja debe ser mayor o igual al precio actual más el incremento mínimo; el vendedor no puede pujar por su producto; un usuario no puede superar su propia puja; solo se puja en subastas abiertas.
- **Reglas extra:** no se elimina un producto con subasta activa, y una subasta vencida se finaliza sola cada minuto y asigna como ganador la puja más alta.

## Estructura
```
src/main/java/com/playnow/subastas/
├── PlaynowSubastasApplication.java   Clase principal (puerto 8082)
├── modelo/          Entidades JPA: Usuario, Producto, Subasta, Puja
├── repositorio/     Interfaces Spring Data JPA
├── dto/             Formularios con sus validaciones
├── servicio/        Reglas de negocio
├── controlador/     Controladores web (páginas)
├── api/             Servicios web REST y sus objetos JSON
└── configuracion/   Cifrado de contraseñas (BCrypt)
src/main/resources/
├── templates/       Vistas Thymeleaf (productos, subastas, fragmentos)
├── static/css/      Estilos responsive
├── messages.properties
└── application.properties
```

## Cómo ejecutarlo
1. Crear la base de datos con el script `database/playnow_postgres.sql` del repositorio:
   ```
   psql -U postgres -c "CREATE DATABASE playnow ENCODING 'UTF8' TEMPLATE template0;"
   psql -U postgres -d playnow -f database/playnow_postgres.sql
   ```
2. (Opcional, para probar el login) ejecutar `bd/contrasenas_prueba.sql`: deja la contraseña `123456` a los usuarios de prueba.
3. En `src/main/resources/application.properties`, poner la contraseña de PostgreSQL en `spring.datasource.password`.
4. Abrir la carpeta en Visual Studio Code y ejecutar `PlaynowSubastasApplication.java` (Run).
5. Entrar a http://localhost:8082 (páginas) o usar la API en http://localhost:8082/api

## Estándares de codificación
Paquetes en minúsculas (`com.playnow.subastas.servicio`), clases en PascalCase (`SubastaServicio`),
métodos y variables en camelCase (`finalizarSubastasVencidas`, `precioActual`), constantes en
MAYÚSCULAS (`DURACION_MAXIMA`) y comentarios Javadoc en las clases y los métodos principales.
