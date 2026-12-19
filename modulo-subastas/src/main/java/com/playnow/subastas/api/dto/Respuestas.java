package com.playnow.subastas.api.dto;

import com.playnow.subastas.modelo.Notificacion;
import com.playnow.subastas.modelo.Producto;
import com.playnow.subastas.modelo.Puja;
import com.playnow.subastas.modelo.Subasta;
import com.playnow.subastas.modelo.SugerenciaIa;
import com.playnow.subastas.modelo.Usuario;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * Objetos JSON que devuelve la API. Se usan en lugar de las entidades
 * para no exponer datos privados, como la contrasena cifrada.
 */
public final class Respuestas {

    private Respuestas() {
    }

    /** Datos publicos de un usuario. */
    public record UsuarioRespuesta(Integer idUsuario, String nombres, String apellidos, String correo,
                                   LocalDate fechaNacimiento, String rol, boolean bloqueado,
                                   LocalDateTime fechaRegistro) {
        public static UsuarioRespuesta desde(Usuario u) {
            return new UsuarioRespuesta(u.getIdUsuario(), u.getNombres(), u.getApellidos(), u.getCorreo(),
                    u.getFechaNacimiento(), u.getRol(), u.isBloqueado(), u.getFechaRegistro());
        }
    }

    /** Resumen del usuario dentro de otros objetos. */
    public record UsuarioResumen(Integer idUsuario, String nombreCompleto) {
        public static UsuarioResumen desde(Usuario u) {
            return u == null ? null : new UsuarioResumen(u.getIdUsuario(), u.getNombreCompleto());
        }
    }

    /** Respuesta del inicio de sesion. */
    public record LoginRespuesta(boolean exito, String mensaje, UsuarioRespuesta usuario) {
    }

    public record ProductoRespuesta(Integer idProducto, String nombre, String descripcion, BigDecimal precioInicial,
                                    String imagenUrl, String categoria, UsuarioResumen vendedor,
                                    LocalDateTime fechaPublicacion) {
        public static ProductoRespuesta desde(Producto p) {
            return new ProductoRespuesta(p.getIdProducto(), p.getNombre(), p.getDescripcion(), p.getPrecioInicial(),
                    p.getImagenUrl(), p.getCategoria(), UsuarioResumen.desde(p.getVendedor()), p.getFechaPublicacion());
        }
    }

    public record SubastaRespuesta(Integer idSubasta, ProductoRespuesta producto, LocalDateTime fechaInicio,
                                   LocalDateTime fechaFin, BigDecimal incrementoMinimo, BigDecimal precioActual,
                                   BigDecimal pujaMinima, String estado, boolean abierta, UsuarioResumen ganador) {
        public static SubastaRespuesta desde(Subasta s) {
            return new SubastaRespuesta(s.getIdSubasta(), ProductoRespuesta.desde(s.getProducto()), s.getFechaInicio(),
                    s.getFechaFin(), s.getIncrementoMinimo(), s.getPrecioActual(), s.getPujaMinima(), s.getEstado(),
                    s.isAbierta(), UsuarioResumen.desde(s.getGanador()));
        }
    }

    public record PujaRespuesta(Integer idPuja, Integer idSubasta, UsuarioResumen usuario, BigDecimal monto,
                                LocalDateTime fechaHora) {
        public static PujaRespuesta desde(Puja p) {
            return new PujaRespuesta(p.getIdPuja(), p.getSubasta().getIdSubasta(), UsuarioResumen.desde(p.getUsuario()),
                    p.getMonto(), p.getFechaHora());
        }
    }

    public record NotificacionRespuesta(Integer idNotificacion, Integer idUsuario, String tipo, String mensaje,
                                        LocalDateTime fechaHora, boolean leida) {
        public static NotificacionRespuesta desde(Notificacion n) {
            return new NotificacionRespuesta(n.getIdNotificacion(), n.getUsuario().getIdUsuario(), n.getTipo(),
                    n.getMensaje(), n.getFechaHora(), n.isLeida());
        }
    }

    public record SugerenciaRespuesta(Integer idSugerencia, Integer idUsuario, Integer idProducto, String motivo) {
        public static SugerenciaRespuesta desde(SugerenciaIa s) {
            return new SugerenciaRespuesta(s.getIdSugerencia(), s.getUsuario().getIdUsuario(),
                    s.getProducto().getIdProducto(), s.getMotivo());
        }
    }

    /** Formato comun de los errores de la API. */
    public record ErrorRespuesta(LocalDateTime fecha, int estado, String error, String mensaje, Map<String, String> campos) {
    }
}
