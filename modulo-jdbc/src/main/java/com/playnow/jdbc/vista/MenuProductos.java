package com.playnow.jdbc.vista;

import com.playnow.jdbc.dao.ProductoDao;
import com.playnow.jdbc.dao.ProductoDaoJdbc;
import com.playnow.jdbc.modelo.Producto;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

/**
 * Menu por consola del modulo de gestion de productos de PlayNow.
 * Permite insertar, consultar, actualizar y eliminar productos.
 */
public class MenuProductos {

    private final ProductoDao productoDao = new ProductoDaoJdbc();
    private final Scanner lector = new Scanner(System.in);

    public static void main(String[] args) {
        new MenuProductos().iniciar();
    }

    public void iniciar() {
        int opcion;
        do {
            mostrarMenu();
            opcion = leerEntero("Elija una opcion: ");
            try {
                ejecutarOpcion(opcion);
            } catch (SQLException e) {
                System.out.println("Error de base de datos: " + e.getMessage());
            }
        } while (opcion != 0);
        System.out.println("Hasta pronto.");
    }

    private void mostrarMenu() {
        System.out.println();
        System.out.println("===== PlayNow - Gestion de productos =====");
        System.out.println("1. Registrar producto");
        System.out.println("2. Listar productos");
        System.out.println("3. Buscar producto por id");
        System.out.println("4. Actualizar producto");
        System.out.println("5. Eliminar producto");
        System.out.println("0. Salir");
    }

    private void ejecutarOpcion(int opcion) throws SQLException {
        switch (opcion) {
            case 1 -> registrarProducto();
            case 2 -> listarProductos();
            case 3 -> buscarProducto();
            case 4 -> actualizarProducto();
            case 5 -> eliminarProducto();
            case 0 -> { }
            default -> System.out.println("Opcion no valida.");
        }
    }

    private void registrarProducto() throws SQLException {
        String nombre = leerTexto("Nombre: ");
        String descripcion = leerTexto("Descripcion: ");
        BigDecimal precio = leerDecimal("Precio inicial: ");
        String imagenUrl = leerTexto("URL de la imagen: ");
        int idVendedor = leerEntero("Id del vendedor: ");
        Producto producto = new Producto(nombre, descripcion, precio, imagenUrl, idVendedor);
        int idGenerado = productoDao.insertar(producto);
        System.out.println("Producto registrado con id " + idGenerado + ".");
    }

    private void listarProductos() throws SQLException {
        List<Producto> productos = productoDao.listarTodos();
        if (productos.isEmpty()) {
            System.out.println("No hay productos registrados.");
            return;
        }
        System.out.println("ID   NOMBRE                       PRECIO INICIAL   VENDEDOR      DESCRIPCION");
        productos.forEach(System.out::println);
    }

    private void buscarProducto() throws SQLException {
        int idProducto = leerEntero("Id del producto: ");
        Optional<Producto> producto = productoDao.buscarPorId(idProducto);
        System.out.println(producto.map(Producto::toString).orElse("No existe un producto con ese id."));
    }

    private void actualizarProducto() throws SQLException {
        int idProducto = leerEntero("Id del producto a actualizar: ");
        Optional<Producto> encontrado = productoDao.buscarPorId(idProducto);
        if (encontrado.isEmpty()) {
            System.out.println("No existe un producto con ese id.");
            return;
        }
        Producto producto = encontrado.get();
        System.out.println("Actual: " + producto);
        System.out.println("(Deje el campo vacio para no cambiarlo)");
        String nombre = leerTexto("Nuevo nombre: ");
        String descripcion = leerTexto("Nueva descripcion: ");
        String precio = leerTexto("Nuevo precio inicial: ");
        String imagenUrl = leerTexto("Nueva URL de la imagen: ");
        if (!nombre.isBlank()) {
            producto.setNombre(nombre);
        }
        if (!descripcion.isBlank()) {
            producto.setDescripcion(descripcion);
        }
        if (!precio.isBlank()) {
            producto.setPrecioInicial(new BigDecimal(precio.trim()));
        }
        if (!imagenUrl.isBlank()) {
            producto.setImagenUrl(imagenUrl);
        }
        boolean actualizado = productoDao.actualizar(producto);
        System.out.println(actualizado ? "Producto actualizado." : "No se pudo actualizar el producto.");
    }

    private void eliminarProducto() throws SQLException {
        int idProducto = leerEntero("Id del producto a eliminar: ");
        String confirmacion = leerTexto("Seguro que desea eliminarlo? (s/n): ");
        if (!confirmacion.equalsIgnoreCase("s")) {
            System.out.println("Operacion cancelada.");
            return;
        }
        boolean eliminado = productoDao.eliminar(idProducto);
        System.out.println(eliminado ? "Producto eliminado." : "No existe un producto con ese id.");
    }

    private String leerTexto(String mensaje) {
        System.out.print(mensaje);
        return lector.nextLine().trim();
    }

    private int leerEntero(String mensaje) {
        while (true) {
            try {
                return Integer.parseInt(leerTexto(mensaje));
            } catch (NumberFormatException e) {
                System.out.println("Debe escribir un numero entero.");
            }
        }
    }

    private BigDecimal leerDecimal(String mensaje) {
        while (true) {
            try {
                return new BigDecimal(leerTexto(mensaje));
            } catch (NumberFormatException e) {
                System.out.println("Debe escribir un numero, por ejemplo 150000.50");
            }
        }
    }
}
