package com.programacion.distribuida.authors.rest;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@Path("/test-simple")
@ApplicationScoped
public class TestRest {

    @GET
    @Produces(MediaType.TEXT_PLAIN)
    public String hello() {
        return "Helidon está funcionando";
    }
}