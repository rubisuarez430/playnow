package com.playnow.jdbc.dao;

import com.playnow.jdbc.conexion.ConexionBD;
import com.playnow.jdbc.modelo.Producto;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementacion del CRUD de productos usando JDBC y sentencias preparadas.
 */
public class ProductoDaoJdbc implements ProductoDao {

    private static final String SQL_INSERTAR =
            "INSERT INTO producto (nombre, descripcion, precio_inicial, imagen_url, id_vendedor) "
            + "VALUES (?, ?, ?, ?, ?) RETURNING id_producto";
    private static final String SQL_LISTAR =
            "SELECT id_producto, nombre, descripcion, precio_inicial, imagen_url, id_vendedor, fecha_publicacion "
            + "FROM producto ORDER BY id_producto";
    private static final String SQL_BUSCAR_POR_ID =
            "SELECT id_producto, nombre, descripcion, precio_inicial, imagen_url, id_vendedor, fecha_publicacion "
            + "FROM producto WHERE id_producto = ?";
    private static final String SQL_ACTUALIZAR =
            "UPDATE producto SET nombre = ?, descripcion = ?, precio_inicial = ?, imagen_url = ? "
            + "WHERE id_producto = ?";
    private static final String SQL_ELIMINAR =
            "DELETE FROM producto WHERE id_producto = ?";

    @Override
    public int insertar(Producto producto) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_INSERTAR)) {
            sentencia.setString(1, producto.getNombre());
            sentencia.setString(2, producto.getDescripcion());
            sentencia.setBigDecimal(3, producto.getPrecioInicial());
            sentencia.setString(4, producto.getImagenUrl());
            sentencia.setInt(5, producto.getIdVendedor());
            try (ResultSet resultado = sentencia.executeQuery()) {
                resultado.next();
                int idGenerado = resultado.getInt("id_producto");
                producto.setIdProducto(idGenerado);
                return idGenerado;
            }
        }
    }

    @Override
    public List<Producto> listarTodos() throws SQLException {
        List<Producto> productos = new ArrayList<>();
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_LISTAR);
             ResultSet resultado = sentencia.executeQuery()) {
            while (resultado.next()) {
                productos.add(mapearProducto(resultado));
            }
        }
        return productos;
    }

    @Override
    public Optional<Producto> buscarPorId(int idProducto) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_BUSCAR_POR_ID)) {
            sentencia.setInt(1, idProducto);
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    return Optional.of(mapearProducto(resultado));
                }
                return Optional.empty();
            }
        }
    }

    @Override
    public boolean actualizar(Producto producto) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_ACTUALIZAR)) {
            sentencia.setString(1, producto.getNombre());
            sentencia.setString(2, producto.getDescripcion());
            sentencia.setBigDecimal(3, producto.getPrecioInicial());
            sentencia.setString(4, producto.getImagenUrl());
            sentencia.setInt(5, producto.getIdProducto());
            return sentencia.executeUpdate() > 0;
        }
    }

    @Override
    public boolean eliminar(int idProducto) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_ELIMINAR)) {
            sentencia.setInt(1, idProducto);
            return sentencia.executeUpdate() > 0;
        }
    }

    private Producto mapearProducto(ResultSet resultado) throws SQLException {
        Producto producto = new Producto();
        producto.setIdProducto(resultado.getInt("id_producto"));
        producto.setNombre(resultado.getString("nombre"));
        producto.setDescripcion(resultado.getString("descripcion"));
        producto.setPrecioInicial(resultado.getBigDecimal("precio_inicial"));
        producto.setImagenUrl(resultado.getString("imagen_url"));
        producto.setIdVendedor(resultado.getInt("id_vendedor"));
        Timestamp fecha = resultado.getTimestamp("fecha_publicacion");
        if (fecha != null) {
            producto.setFechaPublicacion(fecha.toLocalDateTime());
        }
        return producto;
    }
}
