package com.playnow.subastas.servicio;

import com.playnow.subastas.modelo.Notificacion;
import com.playnow.subastas.modelo.Usuario;
import com.playnow.subastas.repositorio.NotificacionRepositorio;
import com.playnow.subastas.repositorio.UsuarioRepositorio;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Crea y consulta las notificaciones de los usuarios.
 */
@Service
public class NotificacionServicio {

    private final NotificacionRepositorio notificacionRepositorio;
    private final UsuarioRepositorio usuarioRepositorio;

    public NotificacionServicio(NotificacionRepositorio notificacionRepositorio, UsuarioRepositorio usuarioRepositorio) {
        this.notificacionRepositorio = notificacionRepositorio;
        this.usuarioRepositorio = usuarioRepositorio;
    }

    @Transactional
    public Notificacion crear(Usuario usuario, String tipo, String mensaje) {
        return notificacionRepositorio.save(new Notificacion(usuario, tipo, mensaje));
    }

    /** Notificaciones de un usuario, de la mas reciente a la mas antigua. */
    @Transactional(readOnly = true)
    public List<Notificacion> listarPorUsuario(Integer idUsuario) {
        if (!usuarioRepositorio.existsById(idUsuario)) {
            throw new RecursoNoEncontradoExcepcion("No existe el usuario con id " + idUsuario + ".");
        }
        return notificacionRepositorio.findByUsuarioIdUsuarioOrderByFechaHoraDesc(idUsuario);
    }

    /** Marca como leidas todas las notificaciones de un usuario y devuelve cuantas cambiaron. */
    @Transactional
    public int marcarTodasLeidas(Integer idUsuario) {
        if (!usuarioRepositorio.existsById(idUsuario)) {
            throw new RecursoNoEncontradoExcepcion("No existe el usuario con id " + idUsuario + ".");
        }
        List<Notificacion> pendientes = notificacionRepositorio.findByUsuarioIdUsuarioAndLeidaFalse(idUsuario);
        pendientes.forEach(n -> n.setLeida(true));
        notificacionRepositorio.saveAll(pendientes);
        return pendientes.size();
    }

    /** Marca una notificacion como leida. */
    @Transactional
    public Notificacion marcarLeida(Integer idNotificacion) {
        Notificacion notificacion = notificacionRepositorio.findById(idNotificacion)
                .orElseThrow(() -> new RecursoNoEncontradoExcepcion("No existe la notificación con id " + idNotificacion + "."));
        notificacion.setLeida(true);
        return notificacionRepositorio.save(notificacion);
    }
}
