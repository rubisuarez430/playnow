package com.playnow.subastas.api;

import com.playnow.subastas.api.dto.Respuestas.NotificacionRespuesta;
import com.playnow.subastas.api.dto.Respuestas.UsuarioRespuesta;
import com.playnow.subastas.servicio.NotificacionServicio;
import com.playnow.subastas.servicio.UsuarioServicio;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Servicios web de consulta de usuarios y sus notificaciones.
 */
@RestController
@RequestMapping("/api")
public class UsuarioApi {

    private final UsuarioServicio usuarioServicio;
    private final NotificacionServicio notificacionServicio;

    public UsuarioApi(UsuarioServicio usuarioServicio, NotificacionServicio notificacionServicio) {
        this.usuarioServicio = usuarioServicio;
        this.notificacionServicio = notificacionServicio;
    }

    /** GET /api/usuarios - lista todos los usuarios. */
    @GetMapping("/usuarios")
    public List<UsuarioRespuesta> listar() {
        return usuarioServicio.listar().stream().map(UsuarioRespuesta::desde).toList();
    }

    /** GET /api/usuarios/{id} - consulta un usuario. */
    @GetMapping("/usuarios/{id}")
    public UsuarioRespuesta buscar(@PathVariable Integer id) {
        return UsuarioRespuesta.desde(usuarioServicio.buscarPorId(id));
    }

    /** GET /api/usuarios/{id}/notificaciones - notificaciones del usuario. */
    @GetMapping("/usuarios/{id}/notificaciones")
    public List<NotificacionRespuesta> notificaciones(@PathVariable Integer id) {
        return notificacionServicio.listarPorUsuario(id).stream().map(NotificacionRespuesta::desde).toList();
    }

    /** PATCH /api/notificaciones/{id}/leida - marca una notificacion como leida. */
    @PatchMapping("/notificaciones/{id}/leida")
    public NotificacionRespuesta marcarLeida(@PathVariable Integer id) {
        return NotificacionRespuesta.desde(notificacionServicio.marcarLeida(id));
    }
}
