package com.playnow.jdbc.dao;

import com.playnow.jdbc.modelo.Producto;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Operaciones de acceso a datos (CRUD) para la tabla producto.
 */
public interface ProductoDao {

    int insertar(Producto producto) throws SQLException;

    List<Producto> listarTodos() throws SQLException;

    Optional<Producto> buscarPorId(int idProducto) throws SQLException;

    boolean actualizar(Producto producto) throws SQLException;

    boolean eliminar(int idProducto) throws SQLException;
}
