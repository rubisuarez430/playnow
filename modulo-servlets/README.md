# PlayNow - Módulo web de productos con Servlets y JSP

Módulo web de PlayNow (plataforma web de subastas) hecho con **Servlets y JSP**
sobre **Apache Tomcat 10**. Permite publicar productos con un formulario y
buscarlos o listarlos.

## Tecnologías
- Java 17 y Maven
- Jakarta Servlet 6 y JSP sobre Apache Tomcat 10.1 (embebido)
- JSTL (etiquetas `c:` y `fmt:`), HTML y CSS

## Qué incluye
| Requisito | Dónde está |
|---|---|
| Formularios HTML con servlets | `registrar.jsp` (publicar producto) e `index.jsp` / `productos.jsp` (buscador), enviados a `ProductoServlet` |
| Método **GET** | Buscador: `GET /productos?buscar=...` → `doGet()` lista o filtra productos |
| Método **POST** | Formulario de publicación: `POST /productos` → `doPost()` valida y registra el producto |
| Elementos de JSP | Directivas (`page`, `include`, `taglib`), declaración `<%! %>`, scriptlet `<% %>`, expresión `<%= %>`, acción `<jsp:include>`, lenguaje de expresiones `${}` y JSTL |

## Estructura
```
src/main/java/com/playnow/web/
├── ServidorPlayNow.java                 Clase principal: arranca Tomcat en el puerto 8081
├── modelo/Producto.java                 Clase del producto
├── repositorio/ProductoRepositorio.java Guarda los productos en memoria
└── servlet/ProductoServlet.java         Servlet con doGet() y doPost()
src/main/webapp/
├── index.jsp                            Página de inicio con buscador (GET)
├── css/estilos.css
└── WEB-INF/
    ├── web.xml
    └── vistas/
        ├── productos.jsp                Lista de productos (JSTL)
        ├── registrar.jsp                Formulario de publicación (POST)
        ├── encabezado.jspf              Barra de navegación (directiva include)
        └── pie.jsp                      Pie de página (jsp:include)
```

## Cómo ejecutarlo
1. Abrir la carpeta `modulo-servlets` en Visual Studio Code.
2. Ejecutar `ServidorPlayNow.java` (Run) y esperar el mensaje `PlayNow disponible en http://localhost:8081`.
3. Abrir http://localhost:8081 en el navegador.

## Estándares de codificación
Paquetes en minúsculas (`com.playnow.web.servlet`), clases en PascalCase (`ProductoServlet`),
métodos y variables en camelCase (`doPost`, `precioInicial`) y constantes en mayúsculas (`VISTA_LISTA`).
