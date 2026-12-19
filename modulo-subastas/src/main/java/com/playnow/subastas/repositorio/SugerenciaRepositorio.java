package com.playnow.subastas.repositorio;

import com.playnow.subastas.modelo.SugerenciaIa;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Consultas de la tabla sugerencia_ia.
 */
public interface SugerenciaRepositorio extends JpaRepository<SugerenciaIa, Integer> {

    List<SugerenciaIa> findByUsuarioIdUsuario(Integer idUsuario);
}
