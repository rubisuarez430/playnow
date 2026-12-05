package com.playnow.backend.repositorio;

import com.playnow.backend.modelo.Usuario;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Guarda los usuarios en memoria mientras la aplicación está encendida.
 * Se usa un mapa seguro para varios hilos porque la API puede recibir
 * varias peticiones al mismo tiempo.
 */
@Repository
public class UsuarioRepositorio {

    private final Map<String, Usuario> usuarios = new ConcurrentHashMap<>();

    /** Guarda el usuario solo si el nombre no existe; devuelve true si lo guardó. */
    public boolean guardarSiNoExiste(Usuario usuario) {
        return usuarios.putIfAbsent(clave(usuario.getNombreUsuario()), usuario) == null;
    }

    /** Busca un usuario por su nombre, sin importar mayúsculas o minúsculas. */
    public Optional<Usuario> buscarPorNombre(String nombreUsuario) {
        return Optional.ofNullable(usuarios.get(clave(nombreUsuario)));
    }

    private String clave(String nombreUsuario) {
        return nombreUsuario.trim().toLowerCase();
    }
}
