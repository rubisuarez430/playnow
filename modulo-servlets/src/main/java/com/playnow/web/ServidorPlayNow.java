package com.playnow.web;

import org.apache.catalina.Context;
import org.apache.catalina.LifecycleException;
import org.apache.catalina.WebResourceRoot;
import org.apache.catalina.startup.Tomcat;
import org.apache.catalina.webresources.DirResourceSet;
import org.apache.catalina.webresources.StandardRoot;

import java.io.File;

/**
 * Clase principal: arranca Apache Tomcat y publica el modulo web de PlayNow
 * en http://localhost:8081
 */
public class ServidorPlayNow {

    private static final int PUERTO = 8081;
    private static final String CARPETA_WEB = "src/main/webapp";
    private static final String CARPETA_CLASES = "target/classes";

    public static void main(String[] args) throws LifecycleException {
        Tomcat tomcat = new Tomcat();
        tomcat.setBaseDir(new File("target/tomcat").getAbsolutePath());
        tomcat.setPort(PUERTO);
        tomcat.getConnector();

        Context contexto = tomcat.addWebapp("", new File(CARPETA_WEB).getAbsolutePath());

        // Permite que Tomcat encuentre los servlets anotados con @WebServlet
        WebResourceRoot recursos = new StandardRoot(contexto);
        recursos.addPreResources(new DirResourceSet(recursos, "/WEB-INF/classes",
                new File(CARPETA_CLASES).getAbsolutePath(), "/"));
        contexto.setResources(recursos);

        tomcat.start();
        System.out.println("PlayNow disponible en http://localhost:" + PUERTO);
        tomcat.getServer().await();
    }
}
