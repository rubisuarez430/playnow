package com.playnow.web.modelo;

import java.math.BigDecimal;

/**
 * Producto publicado para subasta en PlayNow.
 */
public class Producto {

    private int idProducto;
    private String nombre;
    private String descripcion;
    private BigDecimal precioInicial;
    private String categoria;

    public Producto(int idProducto, String nombre, String descripcion, BigDecimal precioInicial, String categoria) {
        this.idProducto = idProducto;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.precioInicial = precioInicial;
        this.categoria = categoria;
    }

    public int getIdProducto() {
        return idProducto;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public BigDecimal getPrecioInicial() {
        return precioInicial;
    }

    public String getCategoria() {
        return categoria;
    }
}
