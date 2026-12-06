package com.playnow.subastas.api;

import com.playnow.subastas.api.dto.Respuestas.ProductoRespuesta;
import com.playnow.subastas.dto.ProductoFormulario;
import com.playnow.subastas.servicio.ProductoServicio;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Servicios web (CRUD) de productos.
 */
@RestController
@RequestMapping("/api/productos")
public class ProductoApi {

    private final ProductoServicio productoServicio;

    public ProductoApi(ProductoServicio productoServicio) {
        this.productoServicio = productoServicio;
    }

    /** GET /api/productos?buscar= - lista o busca productos por nombre. */
    @GetMapping
    public List<ProductoRespuesta> listar(@RequestParam(required = false) String buscar) {
        return productoServicio.listar(buscar).stream().map(ProductoRespuesta::desde).toList();
    }

    /** GET /api/productos/{id} - consulta un producto. */
    @GetMapping("/{id}")
    public ProductoRespuesta buscar(@PathVariable Integer id) {
        return ProductoRespuesta.desde(productoServicio.buscarPorId(id));
    }

    /** POST /api/productos - publica un producto. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductoRespuesta crear(@Valid @RequestBody ProductoFormulario solicitud) {
        return ProductoRespuesta.desde(productoServicio.crear(solicitud));
    }

    /** PUT /api/productos/{id} - actualiza un producto. */
    @PutMapping("/{id}")
    public ProductoRespuesta actualizar(@PathVariable Integer id, @Valid @RequestBody ProductoFormulario solicitud) {
        return ProductoRespuesta.desde(productoServicio.actualizar(id, solicitud));
    }

    /** DELETE /api/productos/{id} - elimina un producto sin subasta activa. */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Integer id) {
        productoServicio.eliminar(id);
    }
}
