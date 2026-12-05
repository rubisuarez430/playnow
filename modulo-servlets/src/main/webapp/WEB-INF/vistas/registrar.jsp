<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%
    // Scriptlet: lista de categorias para el selector del formulario
    String[] categorias = {"Tecnología", "Deportes", "Hogar", "Coleccionables", "Moda", "Otros"};
    request.setAttribute("categorias", categorias);
%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>PlayNow - Publicar producto</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/estilos.css">
</head>
<body>
<%@ include file="encabezado.jspf" %>
<main class="contenedor estrecho">
    <h2>Publicar producto</h2>

    <c:if test="${not empty errores}">
        <div class="alerta error">
            <ul>
                <c:forEach var="error" items="${errores}">
                    <li><c:out value="${error}" /></li>
                </c:forEach>
            </ul>
        </div>
    </c:if>

    <!-- Formulario con metodo POST: los datos viajan en el cuerpo de la peticion -->
    <form class="formulario" action="${pageContext.request.contextPath}/productos" method="post">
        <label for="nombre">Nombre del producto</label>
        <input id="nombre" type="text" name="nombre" value="<c:out value='${param.nombre}' />" required minlength="3" maxlength="150">

        <label for="descripcion">Descripción</label>
        <textarea id="descripcion" name="descripcion" rows="4" required><c:out value="${param.descripcion}" /></textarea>

        <label for="precioInicial">Precio inicial (COP)</label>
        <input id="precioInicial" type="number" name="precioInicial" min="1" step="1" value="<c:out value='${param.precioInicial}' />" required>

        <label for="categoria">Categoría</label>
        <select id="categoria" name="categoria" required>
            <option value="">Seleccione...</option>
            <c:forEach var="cat" items="${categorias}">
                <option value="${cat}" ${param.categoria == cat ? 'selected' : ''}>${cat}</option>
            </c:forEach>
        </select>

        <div class="acciones">
            <button type="submit">Publicar</button>
            <a class="boton secundario" href="${pageContext.request.contextPath}/productos">Cancelar</a>
        </div>
    </form>
</main>
<jsp:include page="pie.jsp" />
</body>
</html>
