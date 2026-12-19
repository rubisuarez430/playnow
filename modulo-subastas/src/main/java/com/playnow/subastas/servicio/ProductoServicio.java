package com.playnow.subastas.servicio;

import com.playnow.subastas.dto.ProductoFormulario;
import com.playnow.subastas.modelo.Categoria;
import com.playnow.subastas.modelo.EstadoSubasta;
import com.playnow.subastas.modelo.Producto;
import com.playnow.subastas.modelo.Usuario;
import com.playnow.subastas.repositorio.ProductoRepositorio;
import com.playnow.subastas.repositorio.SubastaRepositorio;
import com.playnow.subastas.repositorio.UsuarioRepositorio;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Logica de negocio de los productos: publicar, consultar, editar y eliminar.
 */
@Service
public class ProductoServicio {

    /** Imagen que se usa cuando el producto se publica sin URL de imagen. */
    public static final String IMAGEN_POR_DEFECTO = "https://playnow.local/img/sin-imagen.png";

    private final ProductoRepositorio productoRepositorio;
    private final SubastaRepositorio subastaRepositorio;
    private final UsuarioRepositorio usuarioRepositorio;

    public ProductoServicio(ProductoRepositorio productoRepositorio,
                            SubastaRepositorio subastaRepositorio,
                            UsuarioRepositorio usuarioRepositorio) {
        this.productoRepositorio = productoRepositorio;
        this.subastaRepositorio = subastaRepositorio;
        this.usuarioRepositorio = usuarioRepositorio;
    }

    /** Lista todos los productos o los que coinciden con el texto buscado. */
    @Transactional(readOnly = true)
    public List<Producto> listar(String buscar) {
        if (buscar == null || buscar.isBlank()) {
            return productoRepositorio.findAllByOrderByFechaPublicacionDesc();
        }
        return productoRepositorio.findByNombreContainingIgnoreCaseOrderByFechaPublicacionDesc(buscar.trim());
    }

    @Transactional(readOnly = true)
    public Producto buscarPorId(Integer idProducto) {
        return productoRepositorio.findById(idProducto)
                .orElseThrow(() -> new RecursoNoEncontradoExcepcion("No existe el producto con id " + idProducto + "."));
    }

    /** Usuarios que pueden publicar productos (no bloqueados). */
    @Transactional(readOnly = true)
    public List<Usuario> listarVendedores() {
        return usuarioRepositorio.findByBloqueadoFalseOrderByNombresAsc();
    }

    /** Indica si el producto tiene una subasta activa. */
    @Transactional(readOnly = true)
    public boolean tieneSubastaActiva(Integer idProducto) {
        return subastaRepositorio.existsByProductoIdProductoAndEstado(idProducto, EstadoSubasta.ACTIVA);
    }

    /** Ids de los productos que tienen una subasta activa. */
    @Transactional(readOnly = true)
    public Set<Integer> idsConSubastaActiva() {
        return subastaRepositorio.findByEstadoOrderByFechaFinAsc(EstadoSubasta.ACTIVA).stream()
                .map(subasta -> subasta.getProducto().getIdProducto())
                .collect(Collectors.toSet());
    }

    /** Publica un producto nuevo. */
    @Transactional
    public Producto crear(ProductoFormulario formulario) {
        Producto producto = new Producto();
        copiarDatos(formulario, producto);
        producto.setVendedor(buscarVendedor(formulario.getIdVendedor()));
        return productoRepositorio.save(producto);
    }

    /** Actualiza un producto. Si tiene subasta activa no se puede cambiar el precio inicial. */
    @Transactional
    public Producto actualizar(Integer idProducto, ProductoFormulario formulario) {
        Producto producto = buscarPorId(idProducto);
        boolean cambiaPrecio = producto.getPrecioInicial().compareTo(formulario.getPrecioInicial()) != 0;
        if (cambiaPrecio && tieneSubastaActiva(idProducto)) {
            throw new ReglaNegocioExcepcion("precioInicial",
                    "No se puede cambiar el precio inicial porque el producto tiene una subasta activa.");
        }
        copiarDatos(formulario, producto);
        producto.setVendedor(buscarVendedor(formulario.getIdVendedor()));
        return productoRepositorio.save(producto);
    }

    /** Elimina un producto si no tiene una subasta activa. */
    @Transactional
    public void eliminar(Integer idProducto) {
        Producto producto = buscarPorId(idProducto);
        if (tieneSubastaActiva(idProducto)) {
            throw new ReglaNegocioExcepcion(null,
                    "No se puede eliminar \"" + producto.getNombre() + "\" porque tiene una subasta activa.");
        }
        productoRepositorio.delete(producto);
    }

    private Usuario buscarVendedor(Integer idVendedor) {
        Usuario vendedor = usuarioRepositorio.findById(idVendedor)
                .orElseThrow(() -> new ReglaNegocioExcepcion("idVendedor", "El vendedor seleccionado no existe."));
        if (vendedor.isBloqueado()) {
            throw new ReglaNegocioExcepcion("idVendedor", "El vendedor seleccionado está bloqueado.");
        }
        return vendedor;
    }

    private void copiarDatos(ProductoFormulario formulario, Producto producto) {
        producto.setNombre(formulario.getNombre().trim());
        producto.setDescripcion(formulario.getDescripcion().trim());
        producto.setPrecioInicial(formulario.getPrecioInicial());
        boolean sinImagen = formulario.getImagenUrl() == null || formulario.getImagenUrl().isBlank();
        producto.setImagenUrl(sinImagen ? IMAGEN_POR_DEFECTO : formulario.getImagenUrl().trim());
        boolean sinCategoria = formulario.getCategoria() == null || formulario.getCategoria().isBlank();
        producto.setCategoria(sinCategoria ? Categoria.OTROS : formulario.getCategoria());
    }
}
