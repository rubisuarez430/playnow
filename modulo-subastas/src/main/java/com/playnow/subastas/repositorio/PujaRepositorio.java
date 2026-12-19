package com.playnow.subastas.repositorio;

import com.playnow.subastas.modelo.Puja;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Operaciones y consultas de la tabla puja.
 */
public interface PujaRepositorio extends JpaRepository<Puja, Integer> {

    List<Puja> findAllByOrderByFechaHoraDesc();

    /** Historial de pujas de una subasta, de la mas alta a la mas baja. */
    List<Puja> findBySubastaIdSubastaOrderByMontoDesc(Integer idSubasta);

    /** Puja mas alta de una subasta (la que gana al cerrar). */
    Optional<Puja> findFirstBySubastaIdSubastaOrderByMontoDesc(Integer idSubasta);
}
