package com.playnow.backend.servicio;

import com.playnow.backend.excepcion.UsuarioExistenteExcepcion;
import com.playnow.backend.modelo.Usuario;
import com.playnow.backend.repositorio.UsuarioRepositorio;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * Lógica de negocio del registro y el inicio de sesión.
 */
@Service
public class AutenticacionServicio {

    private final UsuarioRepositorio usuarioRepositorio;
    private final PasswordEncoder cifrador;

    public AutenticacionServicio(UsuarioRepositorio usuarioRepositorio, PasswordEncoder cifrador) {
        this.usuarioRepositorio = usuarioRepositorio;
        this.cifrador = cifrador;
    }

    /**
     * Registra un usuario nuevo con la contraseña cifrada.
     *
     * @throws UsuarioExistenteExcepcion si el nombre de usuario ya existe
     */
    public void registrar(String nombreUsuario, String contrasena) {
        Usuario nuevo = new Usuario(nombreUsuario.trim(), cifrador.encode(contrasena));
        if (!usuarioRepositorio.guardarSiNoExiste(nuevo)) {
            throw new UsuarioExistenteExcepcion(nombreUsuario.trim());
        }
    }

    /**
     * Verifica el usuario y la contraseña.
     *
     * @return true si el usuario existe y la contraseña coincide
     */
    public boolean autenticar(String nombreUsuario, String contrasena) {
        return usuarioRepositorio.buscarPorNombre(nombreUsuario)
                .map(usuario -> cifrador.matches(contrasena, usuario.getContrasenaCifrada()))
                .orElse(false);
    }
}
