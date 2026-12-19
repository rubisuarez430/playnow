package com.playnow.subastas.controlador;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Pagina de inicio: redirige a la aplicacion web en React (ruta /app/).
 * Las paginas de administracion con Thymeleaf siguen en /subastas y /productos.
 */
@Controller
public class InicioControlador {

    @GetMapping("/")
    public String inicio() {
        return "redirect:/app/";
    }
}
