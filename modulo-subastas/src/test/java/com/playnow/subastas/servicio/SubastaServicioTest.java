package com.playnow.subastas.servicio;

import com.playnow.subastas.dto.PujaFormulario;
import com.playnow.subastas.dto.SubastaFormulario;
import com.playnow.subastas.modelo.EstadoSubasta;
import com.playnow.subastas.modelo.Notificacion;
import com.playnow.subastas.modelo.Producto;
import com.playnow.subastas.modelo.Puja;
import com.playnow.subastas.modelo.Subasta;
import com.playnow.subastas.modelo.Usuario;
import com.playnow.subastas.repositorio.ProductoRepositorio;
import com.playnow.subastas.repositorio.PujaRepositorio;
import com.playnow.subastas.repositorio.SubastaRepositorio;
import com.playnow.subastas.repositorio.UsuarioRepositorio;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Pruebas unitarias del modulo de subastas y pujas.
 */
class SubastaServicioTest {

    private SubastaRepositorio subastaRepositorio;
    private PujaRepositorio pujaRepositorio;
    private ProductoRepositorio productoRepositorio;
    private UsuarioRepositorio usuarioRepositorio;
    private NotificacionServicio notificacionServicio;
    private SubastaServicio servicio;

    private Usuario vendedor;
    private Usuario camila;
    private Usuario diego;
    private Producto producto;

    @BeforeEach
    void preparar() {
        subastaRepositorio = mock(SubastaRepositorio.class);
        pujaRepositorio = mock(PujaRepositorio.class);
        productoRepositorio = mock(ProductoRepositorio.class);
        usuarioRepositorio = mock(UsuarioRepositorio.class);
        notificacionServicio = mock(NotificacionServicio.class);
        servicio = new SubastaServicio(subastaRepositorio, pujaRepositorio, productoRepositorio,
                usuarioRepositorio, notificacionServicio);

        vendedor = Fabrica.usuario(2, "cliente");
        camila = Fabrica.usuario(3, "cliente");
        diego = Fabrica.usuario(4, "cliente");
        producto = Fabrica.producto(1, vendedor, "450000");
        when(usuarioRepositorio.findById(2)).thenReturn(Optional.of(vendedor));
        when(usuarioRepositorio.findById(3)).thenReturn(Optional.of(camila));
        when(usuarioRepositorio.findById(4)).thenReturn(Optional.of(diego));
        when(productoRepositorio.findById(1)).thenReturn(Optional.of(producto));
        when(subastaRepositorio.save(any(Subasta.class))).thenAnswer(i -> i.getArgument(0));
        when(pujaRepositorio.save(any(Puja.class))).thenAnswer(i -> i.getArgument(0));
    }

    private SubastaFormulario formularioSubasta(LocalDateTime inicio, LocalDateTime fin) {
        SubastaFormulario f = new SubastaFormulario();
        f.setIdProducto(1);
        f.setFechaInicio(inicio);
        f.setFechaFin(fin);
        f.setIncrementoMinimo(new BigDecimal("20000"));
        return f;
    }

    private PujaFormulario formularioPuja(int idUsuario, String monto) {
        PujaFormulario f = new PujaFormulario();
        f.setIdUsuario(idUsuario);
        f.setMonto(new BigDecimal(monto));
        return f;
    }

    @Test
    @DisplayName("Crear una subasta válida deja el precio actual igual al precio inicial")
    void crearSubastaValida() {
        LocalDateTime inicio = LocalDateTime.now().plusMinutes(1);
        Subasta creada = servicio.crear(formularioSubasta(inicio, inicio.plusDays(7)));

        assertEquals(new BigDecimal("450000"), creada.getPrecioActual());
        assertEquals(EstadoSubasta.ACTIVA, creada.getEstado());
    }

    @Test
    @DisplayName("La fecha de cierre debe ser posterior a la de inicio")
    void crearCierreAntesDeInicio() {
        LocalDateTime inicio = LocalDateTime.now().plusDays(2);

        ReglaNegocioExcepcion e = assertThrows(ReglaNegocioExcepcion.class,
                () -> servicio.crear(formularioSubasta(inicio, inicio.minusDays(1))));
        assertEquals("fechaFin", e.getCampo());
    }

    @Test
    @DisplayName("Una subasta no puede durar más de 30 días")
    void crearDuracionExcesiva() {
        LocalDateTime inicio = LocalDateTime.now().plusMinutes(1);

        assertThrows(ReglaNegocioExcepcion.class, () -> servicio.crear(formularioSubasta(inicio, inicio.plusDays(40))));
    }

    @Test
    @DisplayName("Un producto no puede tener dos subastas activas")
    void crearConSubastaActiva() {
        when(subastaRepositorio.existsByProductoIdProductoAndEstado(1, EstadoSubasta.ACTIVA)).thenReturn(true);
        LocalDateTime inicio = LocalDateTime.now().plusMinutes(1);

        assertThrows(ReglaNegocioExcepcion.class, () -> servicio.crear(formularioSubasta(inicio, inicio.plusDays(3))));
    }

    @Test
    @DisplayName("Una puja válida actualiza el precio y notifica al superado y al vendedor")
    void pujarValida() {
        Subasta subasta = Fabrica.subastaAbierta(10, producto, "450000", "20000");
        when(subastaRepositorio.findById(10)).thenReturn(Optional.of(subasta));
        when(pujaRepositorio.findFirstBySubastaIdSubastaOrderByMontoDesc(10))
                .thenReturn(Optional.of(Fabrica.puja(1, subasta, diego, "450000")));

        Puja puja = servicio.pujar(10, formularioPuja(3, "470000"));

        assertEquals(new BigDecimal("470000"), subasta.getPrecioActual());
        assertEquals(camila, puja.getUsuario());
        verify(notificacionServicio).crear(eq(diego), eq(Notificacion.PUJA_SUPERADA), anyString());
        verify(notificacionServicio).crear(eq(vendedor), eq(Notificacion.NUEVA_PUJA), anyString());
    }

    @Test
    @DisplayName("Una puja menor a la puja mínima se rechaza")
    void pujarMenorAlMinimo() {
        Subasta subasta = Fabrica.subastaAbierta(10, producto, "450000", "20000");
        when(subastaRepositorio.findById(10)).thenReturn(Optional.of(subasta));
        when(pujaRepositorio.findFirstBySubastaIdSubastaOrderByMontoDesc(10)).thenReturn(Optional.empty());

        ReglaNegocioExcepcion e = assertThrows(ReglaNegocioExcepcion.class,
                () -> servicio.pujar(10, formularioPuja(3, "460000")));
        assertEquals("monto", e.getCampo());
        verify(pujaRepositorio, never()).save(any(Puja.class));
    }

    @Test
    @DisplayName("El vendedor no puede pujar por su propio producto")
    void pujarVendedor() {
        Subasta subasta = Fabrica.subastaAbierta(10, producto, "450000", "20000");
        when(subastaRepositorio.findById(10)).thenReturn(Optional.of(subasta));

        ReglaNegocioExcepcion e = assertThrows(ReglaNegocioExcepcion.class,
                () -> servicio.pujar(10, formularioPuja(2, "500000")));
        assertEquals("idUsuario", e.getCampo());
    }

    @Test
    @DisplayName("No se puede pujar en una subasta que ya cerró")
    void pujarSubastaCerrada() {
        Subasta subasta = Fabrica.subastaAbierta(10, producto, "450000", "20000");
        subasta.setFechaFin(LocalDateTime.now().minusMinutes(1));
        when(subastaRepositorio.findById(10)).thenReturn(Optional.of(subasta));

        assertThrows(ReglaNegocioExcepcion.class, () -> servicio.pujar(10, formularioPuja(3, "500000")));
    }

    @Test
    @DisplayName("Cerrar una subasta asigna como ganador a la puja más alta")
    void cerrarAhoraAsignaGanador() {
        Subasta subasta = Fabrica.subastaAbierta(10, producto, "470000", "20000");
        when(subastaRepositorio.findById(10)).thenReturn(Optional.of(subasta));
        when(pujaRepositorio.findFirstBySubastaIdSubastaOrderByMontoDesc(10))
                .thenReturn(Optional.of(Fabrica.puja(2, subasta, camila, "470000")));

        Subasta cerrada = servicio.cerrarAhora(10);

        assertEquals(EstadoSubasta.FINALIZADA, cerrada.getEstado());
        assertEquals(camila, cerrada.getGanador());
        verify(notificacionServicio).crear(eq(camila), eq(Notificacion.SUBASTA_GANADA), anyString());
        verify(notificacionServicio).crear(eq(vendedor), eq(Notificacion.SUBASTA_FINALIZADA), anyString());
    }

    @Test
    @DisplayName("Los valores se muestran en formato de pesos colombianos")
    void formatoPesos() {
        assertEquals("$910.000", SubastaServicio.formatearPesos(new BigDecimal("910000")));
        assertEquals("$1.250.000", SubastaServicio.formatearPesos(new BigDecimal("1250000.00")));
    }
}
