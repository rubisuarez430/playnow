package com.playnow.subastas.repositorio;

import com.playnow.subastas.modelo.Subasta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Operaciones y busquedas de la tabla subasta.
 */
public interface SubastaRepositorio extends JpaRepository<Subasta, Integer> {

    List<Subasta> findByEstadoOrderByFechaFinAsc(String estado);

    List<Subasta> findAllByOrderByIdSubastaAsc();

    List<Subasta> findByEstadoAndProductoNombreContainingIgnoreCaseOrderByFechaFinAsc(String estado, String nombre);

    /** Subastas activas cuya fecha de cierre ya paso (se deben finalizar). */
    List<Subasta> findByEstadoAndFechaFinBefore(String estado, LocalDateTime fecha);

    boolean existsByProductoIdProductoAndEstado(Integer idProducto, String estado);
}
