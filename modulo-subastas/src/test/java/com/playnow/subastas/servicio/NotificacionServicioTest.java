package com.playnow.subastas.servicio;

import com.playnow.subastas.modelo.Notificacion;
import com.playnow.subastas.repositorio.NotificacionRepositorio;
import com.playnow.subastas.repositorio.UsuarioRepositorio;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Pruebas unitarias del modulo de notificaciones.
 */
class NotificacionServicioTest {

    private NotificacionRepositorio notificacionRepositorio;
    private UsuarioRepositorio usuarioRepositorio;
    private NotificacionServicio servicio;

    @BeforeEach
    void preparar() {
        notificacionRepositorio = mock(NotificacionRepositorio.class);
        usuarioRepositorio = mock(UsuarioRepositorio.class);
        servicio = new NotificacionServicio(notificacionRepositorio, usuarioRepositorio);
    }

    @Test
    @DisplayName("Marcar todas como leídas cambia solo las pendientes del usuario")
    void marcarTodasLeidas() {
        Notificacion a = new Notificacion(Fabrica.usuario(3, "cliente"), Notificacion.PUJA_SUPERADA, "Mensaje A");
        Notificacion b = new Notificacion(Fabrica.usuario(3, "cliente"), Notificacion.NUEVA_PUJA, "Mensaje B");
        when(usuarioRepositorio.existsById(3)).thenReturn(true);
        when(notificacionRepositorio.findByUsuarioIdUsuarioAndLeidaFalse(3)).thenReturn(List.of(a, b));

        assertEquals(2, servicio.marcarTodasLeidas(3));
        assertTrue(a.isLeida());
        assertTrue(b.isLeida());
    }

    @Test
    @DisplayName("Marcar como leída una notificación que no existe lanza no encontrado (404)")
    void marcarLeidaInexistente() {
        when(notificacionRepositorio.findById(99)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoExcepcion.class, () -> servicio.marcarLeida(99));
    }
}
