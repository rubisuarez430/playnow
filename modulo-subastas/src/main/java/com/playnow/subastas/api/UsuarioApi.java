package com.playnow.subastas.api;

import com.playnow.subastas.api.dto.ActualizarUsuarioSolicitud;
import com.playnow.subastas.api.dto.Respuestas.NotificacionRespuesta;
import com.playnow.subastas.api.dto.Respuestas.SugerenciaRespuesta;
import com.playnow.subastas.api.dto.Respuestas.UsuarioRespuesta;
import com.playnow.subastas.servicio.NotificacionServicio;
import com.playnow.subastas.servicio.UsuarioServicio;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

import java.util.List;
import java.util.Map;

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

    /** PUT /api/usuarios/{id} - actualiza los nombres y apellidos del usuario. */
    @PutMapping("/usuarios/{id}")
    public UsuarioRespuesta actualizar(@PathVariable Integer id, @Valid @RequestBody ActualizarUsuarioSolicitud solicitud) {
        return UsuarioRespuesta.desde(usuarioServicio.actualizarDatos(id, solicitud));
    }

    /** PATCH /api/usuarios/{id}/bloqueo - bloquea o desbloquea a un cliente (administrador). */
    @PatchMapping("/usuarios/{id}/bloqueo")
    public UsuarioRespuesta cambiarBloqueo(@PathVariable Integer id) {
        return UsuarioRespuesta.desde(usuarioServicio.cambiarBloqueo(id));
    }

    /** PATCH /api/usuarios/{id}/notificaciones/leidas - marca todas las notificaciones como leidas. */
    @PatchMapping("/usuarios/{id}/notificaciones/leidas")
    public Map<String, Integer> marcarTodasLeidas(@PathVariable Integer id) {
        return Map.of("actualizadas", notificacionServicio.marcarTodasLeidas(id));
    }

    /** GET /api/usuarios/{id}/sugerencias - productos recomendados para el usuario. */
    @GetMapping("/usuarios/{id}/sugerencias")
    public List<SugerenciaRespuesta> sugerencias(@PathVariable Integer id) {
        return usuarioServicio.listarSugerencias(id).stream().map(SugerenciaRespuesta::desde).toList();
    }
}
