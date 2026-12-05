package com.playnow.web.servlet;

import com.playnow.web.modelo.Producto;
import com.playnow.web.repositorio.ProductoRepositorio;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Servlet del modulo de productos.
 * GET: lista o busca productos. POST: registra un producto desde el formulario.
 */
@WebServlet(name = "ProductoServlet", urlPatterns = "/productos")
public class ProductoServlet extends HttpServlet {

    private static final String VISTA_LISTA = "/WEB-INF/vistas/productos.jsp";
    private static final String VISTA_FORMULARIO = "/WEB-INF/vistas/registrar.jsp";

    private final ProductoRepositorio productoRepositorio = ProductoRepositorio.getInstancia();

    /**
     * Metodo GET: muestra la lista de productos o el resultado de la busqueda.
     */
    @Override
    protected void doGet(HttpServletRequest solicitud, HttpServletResponse respuesta)
            throws ServletException, IOException {
        String accion = solicitud.getParameter("accion");
        if ("nuevo".equals(accion)) {
            solicitud.getRequestDispatcher(VISTA_FORMULARIO).forward(solicitud, respuesta);
            return;
        }
        String buscar = solicitud.getParameter("buscar");
        List<Producto> productos = (buscar == null || buscar.isBlank())
                ? productoRepositorio.listarTodos()
                : productoRepositorio.buscarPorNombre(buscar.trim());
        solicitud.setAttribute("productos", productos);
        solicitud.setAttribute("buscar", buscar);
        solicitud.getRequestDispatcher(VISTA_LISTA).forward(solicitud, respuesta);
    }

    /**
     * Metodo POST: recibe los datos del formulario, los valida y registra el producto.
     */
    @Override
    protected void doPost(HttpServletRequest solicitud, HttpServletResponse respuesta)
            throws ServletException, IOException {
        solicitud.setCharacterEncoding("UTF-8");
        String nombre = limpiar(solicitud.getParameter("nombre"));
        String descripcion = limpiar(solicitud.getParameter("descripcion"));
        String precioTexto = limpiar(solicitud.getParameter("precioInicial"));
        String categoria = limpiar(solicitud.getParameter("categoria"));

        List<String> errores = new ArrayList<>();
        if (nombre.length() < 3) {
            errores.add("El nombre debe tener al menos 3 caracteres.");
        }
        if (descripcion.isEmpty()) {
            errores.add("La descripción es obligatoria.");
        }
        if (categoria.isEmpty()) {
            errores.add("Seleccione una categoría.");
        }
        BigDecimal precioInicial = convertirPrecio(precioTexto);
        if (precioInicial == null) {
            errores.add("El precio inicial debe ser un número mayor que cero.");
        }

        if (!errores.isEmpty()) {
            solicitud.setAttribute("errores", errores);
            solicitud.getRequestDispatcher(VISTA_FORMULARIO).forward(solicitud, respuesta);
            return;
        }

        Producto producto = productoRepositorio.guardar(nombre, descripcion, precioInicial, categoria);
        solicitud.getSession().setAttribute("mensaje",
                "Producto \"" + producto.getNombre() + "\" registrado con el id " + producto.getIdProducto() + ".");
        respuesta.sendRedirect(solicitud.getContextPath() + "/productos");
    }

    private String limpiar(String valor) {
        return valor == null ? "" : valor.trim();
    }

    private BigDecimal convertirPrecio(String precioTexto) {
        try {
            BigDecimal precio = new BigDecimal(precioTexto);
            return precio.signum() > 0 ? precio : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
