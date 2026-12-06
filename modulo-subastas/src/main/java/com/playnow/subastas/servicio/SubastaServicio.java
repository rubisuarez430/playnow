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
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Logica de negocio de las subastas y las pujas.
 */
@Service
public class SubastaServicio {

    /** Margen para aceptar una fecha de inicio igual a la hora actual. */
    private static final Duration MARGEN_INICIO = Duration.ofMinutes(5);
    private static final Duration DURACION_MINIMA = Duration.ofHours(1);
    private static final Duration DURACION_MAXIMA = Duration.ofDays(30);
    private static final String ROL_CLIENTE = "cliente";

    private final SubastaRepositorio subastaRepositorio;
    private final PujaRepositorio pujaRepositorio;
    private final ProductoRepositorio productoRepositorio;
    private final UsuarioRepositorio usuarioRepositorio;
    private final NotificacionServicio notificacionServicio;

    public SubastaServicio(SubastaRepositorio subastaRepositorio,
                           PujaRepositorio pujaRepositorio,
                           ProductoRepositorio productoRepositorio,
                           UsuarioRepositorio usuarioRepositorio,
                           NotificacionServicio notificacionServicio) {
        this.subastaRepositorio = subastaRepositorio;
        this.pujaRepositorio = pujaRepositorio;
        this.productoRepositorio = productoRepositorio;
        this.usuarioRepositorio = usuarioRepositorio;
        this.notificacionServicio = notificacionServicio;
    }

    /** Lista las subastas por estado (activa o finalizada) y nombre del producto. */
    @Transactional(readOnly = true)
    public List<Subasta> listar(String estado, String buscar) {
        if (estado == null || estado.isBlank() || EstadoSubasta.ACTIVA.equalsIgnoreCase(estado)) {
            return listarActivas(buscar);
        }
        if (!EstadoSubasta.FINALIZADA.equalsIgnoreCase(estado)) {
            throw new ReglaNegocioExcepcion("estado", "El estado debe ser 'activa' o 'finalizada'.");
        }
        List<Subasta> finalizadas = listarFinalizadas();
        if (buscar == null || buscar.isBlank()) {
            return finalizadas;
        }
        String criterio = buscar.trim().toLowerCase(java.util.Locale.ROOT);
        return finalizadas.stream()
                .filter(s -> s.getProducto().getNombre().toLowerCase(java.util.Locale.ROOT).contains(criterio))
                .toList();
    }

    /** Lista las subastas activas o las que coinciden con el nombre del producto. */
    @Transactional(readOnly = true)
    public List<Subasta> listarActivas(String buscar) {
        if (buscar == null || buscar.isBlank()) {
            return subastaRepositorio.findByEstadoOrderByFechaFinAsc(EstadoSubasta.ACTIVA);
        }
        return subastaRepositorio.findByEstadoAndProductoNombreContainingIgnoreCaseOrderByFechaFinAsc(
                EstadoSubasta.ACTIVA, buscar.trim());
    }

    @Transactional(readOnly = true)
    public List<Subasta> listarFinalizadas() {
        return subastaRepositorio.findByEstadoOrderByFechaFinAsc(EstadoSubasta.FINALIZADA);
    }

    @Transactional(readOnly = true)
    public Subasta buscarPorId(Integer idSubasta) {
        return subastaRepositorio.findById(idSubasta)
                .orElseThrow(() -> new RecursoNoEncontradoExcepcion("No existe la subasta con id " + idSubasta + "."));
    }

    @Transactional(readOnly = true)
    public List<Puja> listarPujas(Integer idSubasta) {
        return pujaRepositorio.findBySubastaIdSubastaOrderByMontoDesc(idSubasta);
    }

    /** Clientes que pueden pujar (rol cliente y no bloqueados). */
    @Transactional(readOnly = true)
    public List<Usuario> listarClientes() {
        return usuarioRepositorio.findByBloqueadoFalseOrderByNombresAsc().stream()
                .filter(usuario -> ROL_CLIENTE.equals(usuario.getRol()))
                .toList();
    }

    /** Crea una subasta para un producto validando las fechas y que no tenga otra activa. */
    @Transactional
    public Subasta crear(SubastaFormulario formulario) {
        Producto producto = productoRepositorio.findById(formulario.getIdProducto())
                .orElseThrow(() -> new ReglaNegocioExcepcion("idProducto", "El producto seleccionado no existe."));
        if (subastaRepositorio.existsByProductoIdProductoAndEstado(producto.getIdProducto(), EstadoSubasta.ACTIVA)) {
            throw new ReglaNegocioExcepcion("idProducto", "Este producto ya tiene una subasta activa.");
        }
        validarFechas(formulario.getFechaInicio(), formulario.getFechaFin());

        Subasta subasta = new Subasta();
        subasta.setProducto(producto);
        subasta.setFechaInicio(formulario.getFechaInicio());
        subasta.setFechaFin(formulario.getFechaFin());
        subasta.setIncrementoMinimo(formulario.getIncrementoMinimo());
        subasta.setPrecioActual(producto.getPrecioInicial());
        subasta.setEstado(EstadoSubasta.ACTIVA);
        return subastaRepositorio.save(subasta);
    }

    /** Registra una puja si la subasta esta abierta y el monto supera el minimo. */
    @Transactional
    public Puja pujar(Integer idSubasta, PujaFormulario formulario) {
        Subasta subasta = buscarPorId(idSubasta);
        if (!subasta.isAbierta()) {
            throw new ReglaNegocioExcepcion(null, subasta.isProgramada()
                    ? "La subasta todavía no ha comenzado."
                    : "La subasta ya cerró y no recibe más pujas.");
        }

        Usuario usuario = usuarioRepositorio.findById(formulario.getIdUsuario())
                .orElseThrow(() -> new ReglaNegocioExcepcion("idUsuario", "El usuario seleccionado no existe."));
        if (usuario.isBloqueado() || !ROL_CLIENTE.equals(usuario.getRol())) {
            throw new ReglaNegocioExcepcion("idUsuario", "Solo los clientes activos pueden pujar.");
        }
        if (usuario.getIdUsuario().equals(subasta.getProducto().getVendedor().getIdUsuario())) {
            throw new ReglaNegocioExcepcion("idUsuario", "El vendedor no puede pujar por su propio producto.");
        }
        Optional<Puja> pujaMasAlta = pujaRepositorio.findFirstBySubastaIdSubastaOrderByMontoDesc(idSubasta);
        if (pujaMasAlta.isPresent() && pujaMasAlta.get().getUsuario().getIdUsuario().equals(usuario.getIdUsuario())) {
            throw new ReglaNegocioExcepcion("idUsuario", "Este usuario ya tiene la puja más alta.");
        }
        if (formulario.getMonto().compareTo(subasta.getPujaMinima()) < 0) {
            throw new ReglaNegocioExcepcion("monto", "La puja debe ser igual o mayor a $"
                    + String.format(java.util.Locale.US, "%,.0f", subasta.getPujaMinima()).replace(',', '.') + ".");
        }

        // Se avisa al usuario que tenia la puja mas alta que lo superaron
        pujaMasAlta.ifPresent(anterior -> notificacionServicio.crear(anterior.getUsuario(), Notificacion.PUJA_SUPERADA,
                "Tu puja en " + subasta.getProducto().getNombre() + " fue superada."));

        Puja puja = new Puja();
        puja.setSubasta(subasta);
        puja.setUsuario(usuario);
        puja.setMonto(formulario.getMonto());
        subasta.setPrecioActual(formulario.getMonto());
        subastaRepositorio.save(subasta);
        return pujaRepositorio.save(puja);
    }

    /**
     * Cada minuto finaliza las subastas cuya fecha de cierre ya paso
     * y asigna como ganador al usuario con la puja mas alta.
     */
    @Scheduled(fixedRate = 60_000)
    @Transactional
    public void finalizarSubastasVencidas() {
        List<Subasta> vencidas = subastaRepositorio.findByEstadoAndFechaFinBefore(EstadoSubasta.ACTIVA, LocalDateTime.now());
        for (Subasta subasta : vencidas) {
            pujaRepositorio.findFirstBySubastaIdSubastaOrderByMontoDesc(subasta.getIdSubasta())
                    .ifPresent(puja -> {
                        subasta.setGanador(puja.getUsuario());
                        notificacionServicio.crear(puja.getUsuario(), Notificacion.SUBASTA_GANADA,
                                "Ganaste la subasta de " + subasta.getProducto().getNombre() + ".");
                    });
            subasta.setEstado(EstadoSubasta.FINALIZADA);
        }
        subastaRepositorio.saveAll(vencidas);
    }

    private void validarFechas(LocalDateTime fechaInicio, LocalDateTime fechaFin) {
        LocalDateTime ahora = LocalDateTime.now();
        if (fechaInicio.isBefore(ahora.minus(MARGEN_INICIO))) {
            throw new ReglaNegocioExcepcion("fechaInicio", "La fecha de inicio no puede estar en el pasado.");
        }
        if (fechaInicio.isAfter(ahora.plusDays(60))) {
            throw new ReglaNegocioExcepcion("fechaInicio", "La subasta debe empezar dentro de los próximos 60 días.");
        }
        if (!fechaFin.isAfter(fechaInicio)) {
            throw new ReglaNegocioExcepcion("fechaFin", "La fecha de cierre debe ser posterior a la fecha de inicio.");
        }
        Duration duracion = Duration.between(fechaInicio, fechaFin);
        if (duracion.compareTo(DURACION_MINIMA) < 0) {
            throw new ReglaNegocioExcepcion("fechaFin", "La subasta debe durar al menos 1 hora.");
        }
        if (duracion.compareTo(DURACION_MAXIMA) > 0) {
            throw new ReglaNegocioExcepcion("fechaFin", "La subasta no puede durar más de 30 días.");
        }
    }
}
