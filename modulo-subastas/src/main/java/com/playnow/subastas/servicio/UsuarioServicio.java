package com.playnow.subastas.servicio;

import com.playnow.subastas.api.dto.ActualizarUsuarioSolicitud;
import com.playnow.subastas.api.dto.RegistroSolicitud;
import com.playnow.subastas.modelo.SugerenciaIa;
import com.playnow.subastas.modelo.Usuario;
import com.playnow.subastas.repositorio.SugerenciaRepositorio;
import com.playnow.subastas.repositorio.UsuarioRepositorio;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.Period;
import java.util.List;
import java.util.Locale;

/**
 * Logica de negocio de los usuarios: registro, inicio de sesion y consultas.
 */
@Service
public class UsuarioServicio {

    private static final int EDAD_MINIMA = 18;

    private static final String ROL_ADMIN = "admin";

    private final UsuarioRepositorio usuarioRepositorio;
    private final SugerenciaRepositorio sugerenciaRepositorio;
    private final PasswordEncoder codificadorContrasenas;

    public UsuarioServicio(UsuarioRepositorio usuarioRepositorio, SugerenciaRepositorio sugerenciaRepositorio,
                           PasswordEncoder codificadorContrasenas) {
        this.usuarioRepositorio = usuarioRepositorio;
        this.sugerenciaRepositorio = sugerenciaRepositorio;
        this.codificadorContrasenas = codificadorContrasenas;
    }

    /** Registra un cliente nuevo. El correo debe ser unico y el usuario mayor de edad. */
    @Transactional
    public Usuario registrar(RegistroSolicitud solicitud) {
        String correo = solicitud.correo().trim().toLowerCase(Locale.ROOT);
        if (usuarioRepositorio.existsByCorreoIgnoreCase(correo)) {
            throw new ConflictoExcepcion("Ya existe un usuario registrado con el correo " + correo + ".");
        }
        if (Period.between(solicitud.fechaNacimiento(), LocalDate.now()).getYears() < EDAD_MINIMA) {
            throw new ReglaNegocioExcepcion("fechaNacimiento", "Debe ser mayor de 18 años para registrarse.");
        }
        Usuario usuario = new Usuario();
        usuario.setNombres(solicitud.nombres().trim());
        usuario.setApellidos(solicitud.apellidos().trim());
        usuario.setCorreo(correo);
        usuario.setContrasenaHash(codificadorContrasenas.encode(solicitud.contrasena()));
        usuario.setFechaNacimiento(solicitud.fechaNacimiento());
        usuario.setRol("cliente");
        return usuarioRepositorio.save(usuario);
    }

    /** Verifica el correo y la contrasena. Devuelve el usuario si son correctos. */
    @Transactional(readOnly = true)
    public Usuario autenticar(String correo, String contrasena) {
        Usuario usuario = usuarioRepositorio.findByCorreoIgnoreCase(correo.trim())
                .filter(u -> codificadorContrasenas.matches(contrasena, u.getContrasenaHash()))
                .orElseThrow(() -> new CredencialesInvalidasExcepcion("Correo o contraseña incorrectos."));
        if (usuario.isBloqueado()) {
            throw new UsuarioBloqueadoExcepcion("El usuario está bloqueado. Comuníquese con el administrador.");
        }
        return usuario;
    }

    @Transactional(readOnly = true)
    public List<Usuario> listar() {
        return usuarioRepositorio.findAllByOrderByIdUsuarioAsc();
    }

    @Transactional(readOnly = true)
    public Usuario buscarPorId(Integer idUsuario) {
        return usuarioRepositorio.findById(idUsuario)
                .orElseThrow(() -> new RecursoNoEncontradoExcepcion("No existe el usuario con id " + idUsuario + "."));
    }

    /** Actualiza los nombres y apellidos del usuario. */
    @Transactional
    public Usuario actualizarDatos(Integer idUsuario, ActualizarUsuarioSolicitud solicitud) {
        Usuario usuario = buscarPorId(idUsuario);
        usuario.setNombres(solicitud.nombres().trim());
        usuario.setApellidos(solicitud.apellidos().trim());
        return usuarioRepositorio.save(usuario);
    }

    /** Bloquea o desbloquea a un cliente. A un administrador no se le puede bloquear. */
    @Transactional
    public Usuario cambiarBloqueo(Integer idUsuario) {
        Usuario usuario = buscarPorId(idUsuario);
        if (ROL_ADMIN.equals(usuario.getRol())) {
            throw new ReglaNegocioExcepcion(null, "No se puede bloquear a un administrador.");
        }
        usuario.setBloqueado(!usuario.isBloqueado());
        return usuarioRepositorio.save(usuario);
    }

    /** Productos recomendados para el usuario. */
    @Transactional(readOnly = true)
    public List<SugerenciaIa> listarSugerencias(Integer idUsuario) {
        buscarPorId(idUsuario);
        return sugerenciaRepositorio.findByUsuarioIdUsuario(idUsuario);
    }
}
