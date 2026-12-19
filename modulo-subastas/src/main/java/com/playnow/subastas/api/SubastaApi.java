package com.playnow.subastas.api;

import com.playnow.subastas.api.dto.Respuestas.PujaRespuesta;
import com.playnow.subastas.api.dto.Respuestas.SubastaRespuesta;
import com.playnow.subastas.dto.PujaFormulario;
import com.playnow.subastas.dto.SubastaFormulario;
import com.playnow.subastas.servicio.SubastaServicio;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Servicios web de subastas y pujas.
 */
@RestController
@RequestMapping("/api/subastas")
public class SubastaApi {

    private final SubastaServicio subastaServicio;

    public SubastaApi(SubastaServicio subastaServicio) {
        this.subastaServicio = subastaServicio;
    }

    /** GET /api/subastas?estado=activa|finalizada|todas&buscar= - lista subastas. */
    @GetMapping
    public List<SubastaRespuesta> listar(@RequestParam(required = false) String estado,
                                         @RequestParam(required = false) String buscar) {
        return subastaServicio.listar(estado, buscar).stream().map(SubastaRespuesta::desde).toList();
    }

    /** GET /api/subastas/{id} - consulta una subasta. */
    @GetMapping("/{id}")
    public SubastaRespuesta buscar(@PathVariable Integer id) {
        return SubastaRespuesta.desde(subastaServicio.buscarPorId(id));
    }

    /** POST /api/subastas - crea una subasta para un producto. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SubastaRespuesta crear(@Valid @RequestBody SubastaFormulario solicitud) {
        return SubastaRespuesta.desde(subastaServicio.crear(solicitud));
    }

    /** GET /api/subastas/{id}/pujas - historial de pujas de la subasta. */
    @GetMapping("/{id}/pujas")
    public List<PujaRespuesta> pujas(@PathVariable Integer id) {
        subastaServicio.buscarPorId(id);
        return subastaServicio.listarPujas(id).stream().map(PujaRespuesta::desde).toList();
    }

    /** POST /api/subastas/{id}/pujas - registra una puja. */
    @PostMapping("/{id}/pujas")
    @ResponseStatus(HttpStatus.CREATED)
    public PujaRespuesta pujar(@PathVariable Integer id, @Valid @RequestBody PujaFormulario solicitud) {
        return PujaRespuesta.desde(subastaServicio.pujar(id, solicitud));
    }

    /** POST /api/subastas/{id}/cerrar - el administrador cierra la subasta y se declara el ganador. */
    @PostMapping("/{id}/cerrar")
    public SubastaRespuesta cerrar(@PathVariable Integer id) {
        return SubastaRespuesta.desde(subastaServicio.cerrarAhora(id));
    }
}
