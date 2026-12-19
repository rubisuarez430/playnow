package com.playnow.subastas.servicio;

import com.playnow.subastas.api.dto.RegistroSolicitud;
import com.playnow.subastas.modelo.Usuario;
import com.playnow.subastas.repositorio.SugerenciaRepositorio;
import com.playnow.subastas.repositorio.UsuarioRepositorio;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Pruebas unitarias del modulo de usuarios (registro, inicio de sesion y bloqueo).
 */
class UsuarioServicioTest {

    private UsuarioRepositorio usuarioRepositorio;
    private PasswordEncoder codificador;
    private UsuarioServicio servicio;

    @BeforeEach
    void preparar() {
        usuarioRepositorio = mock(UsuarioRepositorio.class);
        codificador = mock(PasswordEncoder.class);
        servicio = new UsuarioServicio(usuarioRepositorio, mock(SugerenciaRepositorio.class), codificador);
        when(usuarioRepositorio.save(any(Usuario.class))).thenAnswer(i -> i.getArgument(0));
    }

    private RegistroSolicitud solicitud(String correo, LocalDate nacimiento) {
        return new RegistroSolicitud("Rubi", "Suarez", correo, "Clave2026", nacimiento);
    }

    @Test
    @DisplayName("Registrar con un correo nuevo guarda el usuario con la contraseña cifrada")
    void registrarCorreoNuevo() {
        when(usuarioRepositorio.existsByCorreoIgnoreCase("nuevo@correo.com")).thenReturn(false);
        when(codificador.encode("Clave2026")).thenReturn("$2a$10$cifrada");

        Usuario creado = servicio.registrar(solicitud(" Nuevo@Correo.com ", LocalDate.of(2001, 5, 20)));

        assertEquals("nuevo@correo.com", creado.getCorreo());
        assertEquals("$2a$10$cifrada", creado.getContrasenaHash());
        assertEquals("cliente", creado.getRol());
        verify(usuarioRepositorio).save(creado);
    }

    @Test
    @DisplayName("Registrar un correo repetido lanza un conflicto (409)")
    void registrarCorreoRepetido() {
        when(usuarioRepositorio.existsByCorreoIgnoreCase("laura@correo.com")).thenReturn(true);

        assertThrows(ConflictoExcepcion.class,
                () -> servicio.registrar(solicitud("laura@correo.com", LocalDate.of(1998, 4, 12))));
        verify(usuarioRepositorio, never()).save(any(Usuario.class));
    }

    @Test
    @DisplayName("Registrar a un menor de edad no está permitido")
    void registrarMenorDeEdad() {
        when(usuarioRepositorio.existsByCorreoIgnoreCase(any())).thenReturn(false);

        ReglaNegocioExcepcion e = assertThrows(ReglaNegocioExcepcion.class,
                () -> servicio.registrar(solicitud("menor@correo.com", LocalDate.now().minusYears(15))));
        assertEquals("fechaNacimiento", e.getCampo());
    }

    @Test
    @DisplayName("Autenticar con credenciales correctas devuelve el usuario")
    void autenticarCorrecto() {
        Usuario usuario = Fabrica.usuario(2, "cliente");
        when(usuarioRepositorio.findByCorreoIgnoreCase(usuario.getCorreo())).thenReturn(Optional.of(usuario));
        when(codificador.matches("123456", usuario.getContrasenaHash())).thenReturn(true);

        assertEquals(usuario, servicio.autenticar(usuario.getCorreo(), "123456"));
    }

    @Test
    @DisplayName("Autenticar con contraseña incorrecta lanza credenciales inválidas (401)")
    void autenticarContrasenaIncorrecta() {
        Usuario usuario = Fabrica.usuario(2, "cliente");
        when(usuarioRepositorio.findByCorreoIgnoreCase(usuario.getCorreo())).thenReturn(Optional.of(usuario));
        when(codificador.matches("mala", usuario.getContrasenaHash())).thenReturn(false);

        assertThrows(CredencialesInvalidasExcepcion.class, () -> servicio.autenticar(usuario.getCorreo(), "mala"));
    }

    @Test
    @DisplayName("Autenticar a un usuario bloqueado lanza usuario bloqueado (403)")
    void autenticarBloqueado() {
        Usuario usuario = Fabrica.usuario(5, "cliente");
        usuario.setBloqueado(true);
        when(usuarioRepositorio.findByCorreoIgnoreCase(usuario.getCorreo())).thenReturn(Optional.of(usuario));
        when(codificador.matches("123456", usuario.getContrasenaHash())).thenReturn(true);

        assertThrows(UsuarioBloqueadoExcepcion.class, () -> servicio.autenticar(usuario.getCorreo(), "123456"));
    }

    @Test
    @DisplayName("Cambiar el bloqueo de un cliente invierte su estado")
    void bloquearCliente() {
        Usuario usuario = Fabrica.usuario(3, "cliente");
        when(usuarioRepositorio.findById(3)).thenReturn(Optional.of(usuario));

        assertTrue(servicio.cambiarBloqueo(3).isBloqueado());
        assertFalse(servicio.cambiarBloqueo(3).isBloqueado());
    }

    @Test
    @DisplayName("No se puede bloquear a un administrador")
    void bloquearAdministrador() {
        when(usuarioRepositorio.findById(1)).thenReturn(Optional.of(Fabrica.usuario(1, "admin")));

        assertThrows(ReglaNegocioExcepcion.class, () -> servicio.cambiarBloqueo(1));
    }

    @Test
    @DisplayName("Buscar un usuario que no existe lanza no encontrado (404)")
    void buscarInexistente() {
        when(usuarioRepositorio.findById(99)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoExcepcion.class, () -> servicio.buscarPorId(99));
    }
}
