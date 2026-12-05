package com.playnow.jdbc.conexion;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Crea la conexion con la base de datos PostgreSQL de PlayNow por medio de JDBC.
 * Los datos de conexion se leen del archivo db.properties.
 */
public final class ConexionBD {

    private static final String ARCHIVO_CONFIGURACION = "db.properties";
    private static final Properties CONFIGURACION = cargarConfiguracion();

    private ConexionBD() {
    }

    /**
     * Abre una nueva conexion con la base de datos.
     *
     * @return conexion abierta
     * @throws SQLException si no se puede conectar
     */
    public static Connection obtenerConexion() throws SQLException {
        String url = CONFIGURACION.getProperty("db.url");
        String usuario = CONFIGURACION.getProperty("db.usuario");
        String contrasena = CONFIGURACION.getProperty("db.contrasena");
        return DriverManager.getConnection(url, usuario, contrasena);
    }

    private static Properties cargarConfiguracion() {
        Properties propiedades = new Properties();
        try (InputStream entrada = ConexionBD.class.getClassLoader().getResourceAsStream(ARCHIVO_CONFIGURACION)) {
            if (entrada == null) {
                throw new IllegalStateException("No se encontro el archivo " + ARCHIVO_CONFIGURACION);
            }
            propiedades.load(entrada);
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo leer el archivo " + ARCHIVO_CONFIGURACION, e);
        }
        return propiedades;
    }
}
