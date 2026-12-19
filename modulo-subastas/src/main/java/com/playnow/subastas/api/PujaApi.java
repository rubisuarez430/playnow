package com.playnow.subastas.api;

import com.playnow.subastas.api.dto.Respuestas.PujaRespuesta;
import com.playnow.subastas.servicio.SubastaServicio;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Servicio web de consulta de todas las pujas (historial y estadisticas).
 */
@RestController
@RequestMapping("/api/pujas")
public class PujaApi {

    private final SubastaServicio subastaServicio;

    public PujaApi(SubastaServicio subastaServicio) {
        this.subastaServicio = subastaServicio;
    }

    /** GET /api/pujas - lista todas las pujas, de la mas reciente a la mas antigua. */
    @GetMapping
    public List<PujaRespuesta> listar() {
        return subastaServicio.listarTodasLasPujas().stream().map(PujaRespuesta::desde).toList();
    }
}
