package com.playnow.backend.controlador;

import com.playnow.backend.dto.CredencialesDto;
import com.playnow.backend.dto.RespuestaDto;
import com.playnow.backend.servicio.AutenticacionServicio;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Servicio web de registro e inicio de sesión.
 * Todas las rutas empiezan por /api/auth.
 */
@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AutenticacionControlador {

    private static final String MENSAJE_EXITO = "Autenticación satisfactoria";
    private static final String MENSAJE_ERROR = "Error en la autenticación";

    private final AutenticacionServicio autenticacionServicio;

    public AutenticacionControlador(AutenticacionServicio autenticacionServicio) {
        this.autenticacionServicio = autenticacionServicio;
    }

    /**
     * POST /api/auth/registro
     * Registra un usuario nuevo. Responde 201 si se creó, 409 si ya existe
     * y 400 si los datos no son válidos.
     */
    @PostMapping("/registro")
    public ResponseEntity<RespuestaDto> registrar(@Valid @RequestBody CredencialesDto credenciales) {
        autenticacionServicio.registrar(credenciales.usuario(), credenciales.contrasena());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new RespuestaDto(true, "Usuario registrado correctamente"));
    }

    /**
     * POST /api/auth/login
     * Recibe usuario y contraseña. Si son correctos responde 200 con
     * "Autenticación satisfactoria"; si no, responde 401 con "Error en la autenticación".
     */
    @PostMapping("/login")
    public ResponseEntity<RespuestaDto> iniciarSesion(@Valid @RequestBody CredencialesDto credenciales) {
        boolean autenticado = autenticacionServicio.autenticar(credenciales.usuario(), credenciales.contrasena());
        if (autenticado) {
            return ResponseEntity.ok(new RespuestaDto(true, MENSAJE_EXITO));
        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new RespuestaDto(false, MENSAJE_ERROR));
    }
}
