package com.playnow.jdbc.modelo;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Representa un producto publicado por un vendedor en PlayNow (tabla producto).
 */
public class Producto {

    private Integer idProducto;
    private String nombre;
    private String descripcion;
    private BigDecimal precioInicial;
    private String imagenUrl;
    private Integer idVendedor;
    private LocalDateTime fechaPublicacion;

    public Producto() {
    }

    public Producto(String nombre, String descripcion, BigDecimal precioInicial, String imagenUrl, Integer idVendedor) {
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.precioInicial = precioInicial;
        this.imagenUrl = imagenUrl;
        this.idVendedor = idVendedor;
    }

    public Integer getIdProducto() {
        return idProducto;
    }

    public void setIdProducto(Integer idProducto) {
        this.idProducto = idProducto;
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

    public Integer getIdVendedor() {
        return idVendedor;
    }

    public void setIdVendedor(Integer idVendedor) {
        this.idVendedor = idVendedor;
    }

    public LocalDateTime getFechaPublicacion() {
        return fechaPublicacion;
    }

    public void setFechaPublicacion(LocalDateTime fechaPublicacion) {
        this.fechaPublicacion = fechaPublicacion;
    }

    @Override
    public String toString() {
        return String.format("%-4d %-28s $%,14.2f  vendedor %-3d  %s",
                idProducto, nombre, precioInicial, idVendedor, descripcion);
    }
}
