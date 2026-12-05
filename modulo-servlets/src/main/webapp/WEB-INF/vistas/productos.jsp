<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>PlayNow - Productos</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/estilos.css">
</head>
<body>
<%@ include file="encabezado.jspf" %>
<fmt:setLocale value="es_CO" />
<main class="contenedor">
    <h2>Productos en subasta</h2>

    <c:if test="${not empty sessionScope.mensaje}">
        <p class="alerta exito">${sessionScope.mensaje}</p>
        <c:remove var="mensaje" scope="session" />
    </c:if>

    <!-- Formulario con metodo GET: los datos viajan en la URL (?buscar=...) -->
    <form class="buscador" action="${pageContext.request.contextPath}/productos" method="get">
        <input type="text" name="buscar" value="${fn:escapeXml(buscar)}" placeholder="Buscar por nombre" aria-label="Buscar producto">
        <button type="submit">Buscar</button>
        <c:if test="${not empty buscar}">
            <a class="enlace" href="${pageContext.request.contextPath}/productos">Ver todos</a>
        </c:if>
    </form>

    <c:choose>
        <c:when test="${empty productos}">
            <p class="vacio">No se encontraron productos<c:if test="${not empty buscar}"> para "<c:out value="${buscar}" />"</c:if>.</p>
        </c:when>
        <c:otherwise>
            <p class="contador">${productos.size()} producto(s)</p>
            <div class="rejilla">
                <c:forEach var="producto" items="${productos}">
                    <article class="tarjeta">
                        <span class="categoria"><c:out value="${producto.categoria}" /></span>
                        <h3><c:out value="${producto.nombre}" /></h3>
                        <p><c:out value="${producto.descripcion}" /></p>
                        <p class="precio">Precio inicial:
                            <strong>$<fmt:formatNumber value="${producto.precioInicial}" pattern="#,##0" /></strong>
                        </p>
                        <span class="id">#${producto.idProducto}</span>
                    </article>
                </c:forEach>
            </div>
        </c:otherwise>
    </c:choose>
</main>
<jsp:include page="pie.jsp" />
</body>
</html>
