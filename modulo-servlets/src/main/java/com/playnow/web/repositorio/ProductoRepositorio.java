package com.playnow.web.repositorio;

import com.playnow.web.modelo.Producto;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Guarda los productos en memoria mientras el servidor esta encendido.
 */
public final class ProductoRepositorio {

    private static final ProductoRepositorio INSTANCIA = new ProductoRepositorio();

    private final List<Producto> productos = Collections.synchronizedList(new ArrayList<>());
    private final AtomicInteger siguienteId = new AtomicInteger(1);

    private ProductoRepositorio() {
        guardar("Bicicleta de montaña", "Rin 29, marco de aluminio, poco uso.", new BigDecimal("850000"), "Deportes");
        guardar("Consola de videojuegos", "Incluye dos controles y tres juegos.", new BigDecimal("1200000"), "Tecnología");
        guardar("Reloj antiguo", "Reloj de bolsillo de colección, funcionando.", new BigDecimal("300000"), "Coleccionables");
    }

    public static ProductoRepositorio getInstancia() {
        return INSTANCIA;
    }

    public Producto guardar(String nombre, String descripcion, BigDecimal precioInicial, String categoria) {
        Producto producto = new Producto(siguienteId.getAndIncrement(), nombre, descripcion, precioInicial, categoria);
        productos.add(producto);
        return producto;
    }

    public List<Producto> listarTodos() {
        synchronized (productos) {
            return new ArrayList<>(productos);
        }
    }

    public List<Producto> buscarPorNombre(String texto) {
        String criterio = texto.toLowerCase(Locale.ROOT);
        List<Producto> resultado = new ArrayList<>();
        for (Producto producto : listarTodos()) {
            if (producto.getNombre().toLowerCase(Locale.ROOT).contains(criterio)) {
                resultado.add(producto);
            }
        }
        return resultado;
    }
}
