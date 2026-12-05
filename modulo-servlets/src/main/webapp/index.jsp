<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.time.LocalTime" %>
<%!
    // Declaracion JSP: metodo disponible en toda la pagina
    private String saludo(int hora) {
        if (hora < 12) return "Buenos días";
        if (hora < 18) return "Buenas tardes";
        return "Buenas noches";
    }
%>
<%
    // Scriptlet: se calcula la hora actual del servidor
    int horaActual = LocalTime.now().getHour();
%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>PlayNow - Inicio</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/estilos.css">
</head>
<body>
<%@ include file="/WEB-INF/vistas/encabezado.jspf" %>
<main class="contenedor">
    <section class="portada">
        <p class="saludo"><%= saludo(horaActual) %>, bienvenido a</p>
        <h1>Play<span>Now</span></h1>
        <p>Publica tus productos y súbelos a subasta. Busca lo que te interesa y puja por ello.</p>

        <!-- Formulario con metodo GET: busca productos por nombre -->
        <form class="buscador" action="${pageContext.request.contextPath}/productos" method="get">
            <input type="text" name="buscar" placeholder="¿Qué estás buscando?" aria-label="Buscar producto">
            <button type="submit">Buscar</button>
        </form>

        <a class="boton secundario" href="${pageContext.request.contextPath}/productos?accion=nuevo">Publicar un producto</a>
    </section>
</main>
<jsp:include page="/WEB-INF/vistas/pie.jsp" />
</body>
</html>
