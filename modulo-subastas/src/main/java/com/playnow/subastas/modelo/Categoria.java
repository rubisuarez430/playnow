package com.playnow.subastas.modelo;

import java.util.Set;

/**
 * Categorias permitidas para los productos de PlayNow.
 */
public final class Categoria {

    public static final String OTROS = "otros";
    public static final Set<String> VALIDAS =
            Set.of("deportes", "tecnologia", "coleccion", "hogar", "moda", "arte", OTROS);

    private Categoria() {
    }
}
