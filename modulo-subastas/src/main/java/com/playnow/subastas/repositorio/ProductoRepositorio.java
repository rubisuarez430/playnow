package com.playnow.subastas.repositorio;

import com.playnow.subastas.modelo.Producto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Operaciones CRUD y busquedas de la tabla producto.
 */
public interface ProductoRepositorio extends JpaRepository<Producto, Integer> {

    List<Producto> findAllByOrderByFechaPublicacionDesc();

    List<Producto> findByNombreContainingIgnoreCaseOrderByFechaPublicacionDesc(String nombre);
}
