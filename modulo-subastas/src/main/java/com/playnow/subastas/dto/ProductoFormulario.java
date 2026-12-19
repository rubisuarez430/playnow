package com.playnow.subastas.dto;

import com.playnow.subastas.modelo.Producto;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * Datos del formulario para publicar o editar un producto, con sus validaciones.
 */
public class ProductoFormulario {

    @NotBlank(message = "El nombre es obligatorio.")
    @Size(min = 3, max = 150, message = "El nombre debe tener entre 3 y 150 caracteres.")
    @Pattern(regexp = "^[\\p{L}0-9 .,()/#'\"-]*$",
            message = "El nombre solo puede tener letras, números, espacios y los signos . , - ( ) / #")
    private String nombre;

    @NotBlank(message = "La descripción es obligatoria.")
    @Size(min = 10, max = 1000, message = "La descripción debe tener entre 10 y 1000 caracteres.")
    @Pattern(regexp = "^[^<>{}]*$", message = "La descripción no puede tener los caracteres < > { }")
    private String descripcion;

    @NotNull(message = "El precio inicial es obligatorio.")
    @DecimalMin(value = "1000.00", message = "El precio inicial mínimo es $1.000.")
    @DecimalMax(value = "99999999.99", message = "El precio inicial máximo es $99.999.999.")
    @Digits(integer = 8, fraction = 2, message = "El precio puede tener máximo 8 cifras enteras y 2 decimales.")
    private BigDecimal precioInicial;

    /** Opcional: si no se envia, se usa una imagen por defecto. */
    @Size(max = 255, message = "La URL no puede superar 255 caracteres.")
    @Pattern(regexp = "^(https?://\\S+)?$", message = "La URL debe empezar por http:// o https:// y no tener espacios.")
    private String imagenUrl;

    /** Opcional: si no se envia, el producto queda en la categoria "otros". */
    @Pattern(regexp = "^(deportes|tecnologia|coleccion|hogar|moda|arte|otros)?$",
            message = "La categoría debe ser deportes, tecnologia, coleccion, hogar, moda, arte u otros.")
    private String categoria;

    @NotNull(message = "Seleccione el vendedor.")
    private Integer idVendedor;

    /** Crea el formulario con los datos de un producto existente (para editar). */
    public static ProductoFormulario desde(Producto producto) {
        ProductoFormulario formulario = new ProductoFormulario();
        formulario.setNombre(producto.getNombre());
        formulario.setDescripcion(producto.getDescripcion());
        formulario.setPrecioInicial(producto.getPrecioInicial());
        formulario.setImagenUrl(producto.getImagenUrl());
        formulario.setCategoria(producto.getCategoria());
        formulario.setIdVendedor(producto.getVendedor().getIdUsuario());
        return formulario;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public BigDecimal getPrecioInicial() {
        return precioInicial;
    }

    public void setPrecioInicial(BigDecimal precioInicial) {
        this.precioInicial = precioInicial;
    }

    public String getImagenUrl() {
        return imagenUrl;
    }

    public void setImagenUrl(String imagenUrl) {
        this.imagenUrl = imagenUrl;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public Integer getIdVendedor() {
        return idVendedor;
    }

    public void setIdVendedor(Integer idVendedor) {
        this.idVendedor = idVendedor;
    }
}
