package com.playnow.subastas.servicio;

import com.playnow.subastas.dto.ProductoFormulario;
import com.playnow.subastas.modelo.EstadoSubasta;
import com.playnow.subastas.modelo.Producto;
import com.playnow.subastas.modelo.Usuario;
import com.playnow.subastas.repositorio.ProductoRepositorio;
import com.playnow.subastas.repositorio.SubastaRepositorio;
import com.playnow.subastas.repositorio.UsuarioRepositorio;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Pruebas unitarias del modulo de productos.
 */
class ProductoServicioTest {

    private ProductoRepositorio productoRepositorio;
    private SubastaRepositorio subastaRepositorio;
    private UsuarioRepositorio usuarioRepositorio;
    private ProductoServicio servicio;
    private Usuario vendedor;

    @BeforeEach
    void preparar() {
        productoRepositorio = mock(ProductoRepositorio.class);
        subastaRepositorio = mock(SubastaRepositorio.class);
        usuarioRepositorio = mock(UsuarioRepositorio.class);
        servicio = new ProductoServicio(productoRepositorio, subastaRepositorio, usuarioRepositorio);
        vendedor = Fabrica.usuario(2, "cliente");
        when(usuarioRepositorio.findById(2)).thenReturn(Optional.of(vendedor));
        when(productoRepositorio.save(any(Producto.class))).thenAnswer(i -> i.getArgument(0));
    }

    private ProductoFormulario formulario(String precio) {
        ProductoFormulario f = new ProductoFormulario();
        f.setNombre("Guitarra acustica");
        f.setDescripcion("Guitarra con cuerdas nuevas y estuche.");
        f.setPrecioInicial(new BigDecimal(precio));
        f.setIdVendedor(2);
        return f;
    }

    @Test
    @DisplayName("Publicar sin imagen ni categoría usa los valores por defecto")
    void crearConValoresPorDefecto() {
        Producto creado = servicio.crear(formulario("450000"));

        assertEquals("Guitarra acustica", creado.getNombre());
        assertEquals(ProductoServicio.IMAGEN_POR_DEFECTO, creado.getImagenUrl());
        assertEquals("otros", creado.getCategoria());
        assertEquals(vendedor, creado.getVendedor());
    }

    @Test
    @DisplayName("Publicar con categoría la guarda en el producto")
    void crearConCategoria() {
        ProductoFormulario f = formulario("450000");
        f.setCategoria("arte");

        assertEquals("arte", servicio.crear(f).getCategoria());
    }

    @Test
    @DisplayName("Un vendedor bloqueado no puede publicar")
    void crearVendedorBloqueado() {
        vendedor.setBloqueado(true);

        assertThrows(ReglaNegocioExcepcion.class, () -> servicio.crear(formulario("450000")));
        verify(productoRepositorio, never()).save(any(Producto.class));
    }

    @Test
    @DisplayName("No se cambia el precio de un producto con subasta activa")
    void actualizarPrecioConSubastaActiva() {
        when(productoRepositorio.findById(1)).thenReturn(Optional.of(Fabrica.producto(1, vendedor, "450000")));
        when(subastaRepositorio.existsByProductoIdProductoAndEstado(1, EstadoSubasta.ACTIVA)).thenReturn(true);

        ReglaNegocioExcepcion e = assertThrows(ReglaNegocioExcepcion.class,
                () -> servicio.actualizar(1, formulario("500000")));
        assertEquals("precioInicial", e.getCampo());
    }

    @Test
    @DisplayName("No se elimina un producto con subasta activa")
    void eliminarConSubastaActiva() {
        Producto producto = Fabrica.producto(1, vendedor, "450000");
        when(productoRepositorio.findById(1)).thenReturn(Optional.of(producto));
        when(subastaRepositorio.existsByProductoIdProductoAndEstado(1, EstadoSubasta.ACTIVA)).thenReturn(true);

        assertThrows(ReglaNegocioExcepcion.class, () -> servicio.eliminar(1));
        verify(productoRepositorio, never()).delete(producto);
    }

    @Test
    @DisplayName("Un producto sin subasta activa se elimina")
    void eliminarSinSubasta() {
        Producto producto = Fabrica.producto(1, vendedor, "450000");
        when(productoRepositorio.findById(1)).thenReturn(Optional.of(producto));
        when(subastaRepositorio.existsByProductoIdProductoAndEstado(1, EstadoSubasta.ACTIVA)).thenReturn(false);

        servicio.eliminar(1);

        verify(productoRepositorio).delete(producto);
    }

    @Test
    @DisplayName("Buscar un producto que no existe lanza no encontrado (404)")
    void buscarInexistente() {
        when(productoRepositorio.findById(99)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoExcepcion.class, () -> servicio.buscarPorId(99));
    }
}
