package com.programacion.distribuida.books;

import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;

@ApplicationPath("/")
    public class RestApplication extends Application {
    // No hace falta poner nada más, el escaneo automático funcionará ahora
}