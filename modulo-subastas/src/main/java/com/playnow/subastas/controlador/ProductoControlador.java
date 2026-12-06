package com.playnow.subastas.controlador;

import com.playnow.subastas.dto.ProductoFormulario;
import com.playnow.subastas.modelo.Producto;
import com.playnow.subastas.servicio.ProductoServicio;
import com.playnow.subastas.servicio.ReglaNegocioExcepcion;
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

/**
 * Controlador de productos: listar, buscar, publicar, editar y eliminar.
 */
@Controller
@RequestMapping("/productos")
public class ProductoControlador {

    private static final String VISTA_FORMULARIO = "productos/formulario";

    private final ProductoServicio productoServicio;

    public ProductoControlador(ProductoServicio productoServicio) {
        this.productoServicio = productoServicio;
    }

    /** HU-02: lista y busca productos por nombre. */
    @GetMapping
    public String listar(@RequestParam(required = false) String buscar, Model modelo) {
        modelo.addAttribute("productos", productoServicio.listar(buscar));
        modelo.addAttribute("buscar", buscar);
        modelo.addAttribute("conSubastaActiva", productoServicio.idsConSubastaActiva());
        return "productos/lista";
    }

    /** HU-01: muestra el formulario para publicar un producto. */
    @GetMapping("/nuevo")
    public String nuevo(Model modelo) {
        modelo.addAttribute("producto", new ProductoFormulario());
        return mostrarFormulario(modelo, null);
    }

    /** HU-01: guarda el producto nuevo si pasa las validaciones. */
    @PostMapping
    public String crear(@Valid @ModelAttribute("producto") ProductoFormulario formulario,
                        BindingResult errores, Model modelo, RedirectAttributes redireccion) {
        if (errores.hasErrors()) {
            return mostrarFormulario(modelo, null);
        }
        try {
            Producto producto = productoServicio.crear(formulario);
            redireccion.addFlashAttribute("exito", "Producto \"" + producto.getNombre() + "\" publicado correctamente.");
            return "redirect:/productos";
        } catch (ReglaNegocioExcepcion e) {
            agregarError(errores, e);
            return mostrarFormulario(modelo, null);
        }
    }

    /** HU-03: muestra el formulario con los datos del producto a editar. */
    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Integer id, Model modelo) {
        modelo.addAttribute("producto", ProductoFormulario.desde(productoServicio.buscarPorId(id)));
        return mostrarFormulario(modelo, id);
    }

    /** HU-03: guarda los cambios del producto. */
    @PostMapping("/{id}")
    public String actualizar(@PathVariable Integer id,
                             @Valid @ModelAttribute("producto") ProductoFormulario formulario,
                             BindingResult errores, Model modelo, RedirectAttributes redireccion) {
        if (errores.hasErrors()) {
            return mostrarFormulario(modelo, id);
        }
        try {
            productoServicio.actualizar(id, formulario);
            redireccion.addFlashAttribute("exito", "Producto actualizado correctamente.");
            return "redirect:/productos";
        } catch (ReglaNegocioExcepcion e) {
            agregarError(errores, e);
            return mostrarFormulario(modelo, id);
        }
    }

    /** HU-03: elimina el producto si no tiene subasta activa. */
    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Integer id, RedirectAttributes redireccion) {
        try {
            productoServicio.eliminar(id);
            redireccion.addFlashAttribute("exito", "Producto eliminado correctamente.");
        } catch (ReglaNegocioExcepcion e) {
            redireccion.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/productos";
    }

    private String mostrarFormulario(Model modelo, Integer idProducto) {
        modelo.addAttribute("idProducto", idProducto);
        modelo.addAttribute("vendedores", productoServicio.listarVendedores());
        return VISTA_FORMULARIO;
    }

    private void agregarError(BindingResult errores, ReglaNegocioExcepcion e) {
        if (e.getCampo() == null) {
            errores.reject("reglaNegocio", e.getMessage());
        } else {
            errores.rejectValue(e.getCampo(), "reglaNegocio", e.getMessage());
        }
    }
}
