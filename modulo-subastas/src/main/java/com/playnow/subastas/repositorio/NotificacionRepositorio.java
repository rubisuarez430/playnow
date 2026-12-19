package com.playnow.subastas.repositorio;

import com.playnow.subastas.modelo.Notificacion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Consultas de la tabla notificacion.
 */
public interface NotificacionRepositorio extends JpaRepository<Notificacion, Integer> {

    List<Notificacion> findByUsuarioIdUsuarioOrderByFechaHoraDesc(Integer idUsuario);

    List<Notificacion> findByUsuarioIdUsuarioAndLeidaFalse(Integer idUsuario);
}
