package com.playnow.subastas.servicio;

import com.playnow.subastas.modelo.EstadoSubasta;
import com.playnow.subastas.modelo.Producto;
import com.playnow.subastas.modelo.Puja;
import com.playnow.subastas.modelo.Subasta;
import com.playnow.subastas.modelo.Usuario;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Crea objetos de prueba para las pruebas unitarias de los servicios.
 */
final class Fabrica {

    private Fabrica() {
    }

    /** Asigna un valor a un campo privado (por ejemplo, el id que normalmente genera la base de datos). */
    static <T> T conCampo(T objeto, String campo, Object valor) {
        try {
            Field f = objeto.getClass().getDeclaredField(campo);
            f.setAccessible(true);
            f.set(objeto, valor);
            return objeto;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    static Usuario usuario(int id, String rol) {
        Usuario u = new Usuario();
        u.setNombres("Usuario");
        u.setApellidos("Prueba " + id);
        u.setCorreo("usuario" + id + "@correo.com");
        u.setContrasenaHash("hash-" + id);
        u.setFechaNacimiento(LocalDate.of(2000, 1, 1));
        u.setRol(rol);
        return conCampo(u, "idUsuario", id);
    }

    static Producto producto(int id, Usuario vendedor, String precio) {
        Producto p = new Producto();
        p.setNombre("Producto " + id);
        p.setDescripcion("Descripcion del producto de prueba");
        p.setPrecioInicial(new BigDecimal(precio));
        p.setImagenUrl("https://playnow.local/img/p.png");
        p.setVendedor(vendedor);
        return conCampo(p, "idProducto", id);
    }

    /** Subasta abierta: empezo hace una hora y cierra en un dia. */
    static Subasta subastaAbierta(int id, Producto producto, String precioActual, String incremento) {
        Subasta s = new Subasta();
        s.setProducto(producto);
        s.setFechaInicio(LocalDateTime.now().minusHours(1));
        s.setFechaFin(LocalDateTime.now().plusDays(1));
        s.setPrecioActual(new BigDecimal(precioActual));
        s.setIncrementoMinimo(new BigDecimal(incremento));
        s.setEstado(EstadoSubasta.ACTIVA);
        return conCampo(s, "idSubasta", id);
    }

    static Puja puja(int id, Subasta subasta, Usuario usuario, String monto) {
        Puja p = new Puja();
        p.setSubasta(subasta);
        p.setUsuario(usuario);
        p.setMonto(new BigDecimal(monto));
        return conCampo(p, "idPuja", id);
    }
}
