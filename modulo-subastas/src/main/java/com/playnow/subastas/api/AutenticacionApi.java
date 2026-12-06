package com.playnow.subastas.api;

import com.playnow.subastas.api.dto.LoginSolicitud;
import com.playnow.subastas.api.dto.RegistroSolicitud;
import com.playnow.subastas.api.dto.Respuestas.LoginRespuesta;
import com.playnow.subastas.api.dto.Respuestas.UsuarioRespuesta;
import com.playnow.subastas.modelo.Usuario;
import com.playnow.subastas.servicio.UsuarioServicio;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Servicios web de registro e inicio de sesion.
 */
@RestController
@RequestMapping("/api/auth")
public class AutenticacionApi {

    private final UsuarioServicio usuarioServicio;

    public AutenticacionApi(UsuarioServicio usuarioServicio) {
        this.usuarioServicio = usuarioServicio;
    }

    /** POST /api/auth/registro - registra un cliente nuevo. */
    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioRespuesta registrar(@Valid @RequestBody RegistroSolicitud solicitud) {
        return UsuarioRespuesta.desde(usuarioServicio.registrar(solicitud));
    }

    /** POST /api/auth/login - valida el correo y la contrasena. */
    @PostMapping("/login")
    public LoginRespuesta iniciarSesion(@Valid @RequestBody LoginSolicitud solicitud) {
        Usuario usuario = usuarioServicio.autenticar(solicitud.correo(), solicitud.contrasena());
        return new LoginRespuesta(true, "Autenticación satisfactoria", UsuarioRespuesta.desde(usuario));
    }
}
