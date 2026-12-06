package com.playnow.subastas.controlador;

import com.playnow.subastas.dto.PujaFormulario;
import com.playnow.subastas.dto.SubastaFormulario;
import com.playnow.subastas.modelo.Subasta;
import com.playnow.subastas.servicio.ProductoServicio;
import com.playnow.subastas.servicio.ReglaNegocioExcepcion;
import com.playnow.subastas.servicio.SubastaServicio;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/**
 * Controlador de subastas: listar, ver detalle, crear y pujar.
 */
@Controller
@RequestMapping("/subastas")
public class SubastaControlador {

    private final SubastaServicio subastaServicio;
    private final ProductoServicio productoServicio;

    public SubastaControlador(SubastaServicio subastaServicio, ProductoServicio productoServicio) {
        this.subastaServicio = subastaServicio;
        this.productoServicio = productoServicio;
    }

    /** HU-05: lista las subastas activas y las finalizadas, con buscador. */
    @GetMapping
    public String listar(@RequestParam(required = false) String buscar, Model modelo) {
        modelo.addAttribute("subastas", subastaServicio.listarActivas(buscar));
        modelo.addAttribute("finalizadas", subastaServicio.listarFinalizadas());
        modelo.addAttribute("buscar", buscar);
        return "subastas/lista";
    }

    /** HU-05: detalle de una subasta con su historial de pujas. */
    @GetMapping("/{id}")
    public String detalle(@PathVariable Integer id, Model modelo) {
        modelo.addAttribute("puja", new PujaFormulario());
        return mostrarDetalle(id, modelo);
    }

    /** HU-06: registra una puja en la subasta. */
    @PostMapping("/{id}/pujas")
    public String pujar(@PathVariable Integer id,
                        @Valid @ModelAttribute("puja") PujaFormulario formulario,
                        BindingResult errores, Model modelo, RedirectAttributes redireccion) {
        if (errores.hasErrors()) {
            return mostrarDetalle(id, modelo);
        }
        try {
            subastaServicio.pujar(id, formulario);
            redireccion.addFlashAttribute("exito", "Puja registrada correctamente.");
            return "redirect:/subastas/" + id;
        } catch (ReglaNegocioExcepcion e) {
            if (e.getCampo() == null) {
                // Error general (por ejemplo, la subasta ya cerro): se muestra como alerta
                redireccion.addFlashAttribute("error", e.getMessage());
                return "redirect:/subastas/" + id;
            }
            agregarError(errores, e);
            return mostrarDetalle(id, modelo);
        }
    }

    /** HU-04: formulario para crear una subasta de un producto. */
    @GetMapping("/nueva")
    public String nueva(@RequestParam("producto") Integer idProducto, Model modelo) {
        SubastaFormulario formulario = new SubastaFormulario();
        formulario.setIdProducto(idProducto);
        LocalDateTime inicio = LocalDateTime.now().plusMinutes(10).truncatedTo(ChronoUnit.MINUTES);
        formulario.setFechaInicio(inicio);
        formulario.setFechaFin(inicio.plusDays(7));
        formulario.setIncrementoMinimo(new BigDecimal("10000"));
        modelo.addAttribute("subasta", formulario);
        return mostrarFormularioSubasta(idProducto, modelo);
    }

    /** HU-04: guarda la subasta si las fechas y el incremento son validos. */
    @PostMapping
    public String crear(@Valid @ModelAttribute("subasta") SubastaFormulario formulario,
                        BindingResult errores, Model modelo, RedirectAttributes redireccion) {
        if (formulario.getIdProducto() == null) {
            return "redirect:/productos";
        }
        if (errores.hasErrors()) {
            return mostrarFormularioSubasta(formulario.getIdProducto(), modelo);
        }
        try {
            Subasta subasta = subastaServicio.crear(formulario);
            redireccion.addFlashAttribute("exito", "Subasta creada correctamente.");
            return "redirect:/subastas/" + subasta.getIdSubasta();
        } catch (ReglaNegocioExcepcion e) {
            agregarError(errores, e);
            return mostrarFormularioSubasta(formulario.getIdProducto(), modelo);
        }
    }

    private String mostrarDetalle(Integer id, Model modelo) {
        modelo.addAttribute("subasta", subastaServicio.buscarPorId(id));
        modelo.addAttribute("pujas", subastaServicio.listarPujas(id));
        modelo.addAttribute("clientes", subastaServicio.listarClientes());
        return "subastas/detalle";
    }

    private String mostrarFormularioSubasta(Integer idProducto, Model modelo) {
        modelo.addAttribute("producto", productoServicio.buscarPorId(idProducto));
        return "subastas/formulario";
    }

    private void agregarError(BindingResult errores, ReglaNegocioExcepcion e) {
        if (e.getCampo() == null) {
            errores.reject("reglaNegocio", e.getMessage());
        } else {
            errores.rejectValue(e.getCampo(), "reglaNegocio", e.getMessage());
        }
    }
}
