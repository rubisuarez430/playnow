package com.playnow.subastas.repositorio;

import com.playnow.subastas.modelo.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Consultas de la tabla usuario.
 */
public interface UsuarioRepositorio extends JpaRepository<Usuario, Integer> {

    /** Usuarios no bloqueados, ordenados por nombre. */
    List<Usuario> findByBloqueadoFalseOrderByNombresAsc();

    List<Usuario> findAllByOrderByIdUsuarioAsc();

    Optional<Usuario> findByCorreoIgnoreCase(String correo);

    boolean existsByCorreoIgnoreCase(String correo);
}
