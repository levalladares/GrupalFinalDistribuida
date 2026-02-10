package com.programacion.distribuida.authors.rest;

import com.programacion.distribuida.authors.db.Author;
import com.programacion.distribuida.authors.repo.AuthorRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.config.Config;
import org.eclipse.microprofile.config.ConfigProvider;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.util.List;
import java.util.stream.Collectors;

@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@ApplicationScoped
@Path("/authors")
public class AuthorRest {

    @Inject
    AuthorRepository authorRepository;

    @Inject
    @ConfigProperty(name = "server.port", defaultValue = "8080") // CAMBIO: Clave estándar de Helidon
    Integer httpPort;

    @GET
    public List<Author> findAll() {
        // CAMBIO: Método definido manualmente en tu repositorio
        return authorRepository.findAll();
    }

    @GET
    @Path("/{id}")
    public Response findById(@PathParam("id") Integer id) {
        // CAMBIO: Panache usaba Optional, JPA estándar devuelve el objeto o null
        Author obj = authorRepository.findById(id);

        if (obj == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        // Lógica de negocio original
        obj.setName(obj.getName() + " " + httpPort);
        return Response.ok(obj).build();
    }

    @GET
    @Path("/find/{isbn}")
    public List<Author> findByBook(@PathParam("isbn") String isbn) {
        return authorRepository.findByBook(isbn).stream()
                .map(obj -> {
                    var newName = String.format("%s (%s)", obj.getName(), httpPort);
                    obj.setName(newName);
                    return obj;
                })
                .collect(Collectors.toList());
    }

    @GET
    @Path("/test")
    public String test() {
        Config config = ConfigProvider.getConfig();

        // Imprimir fuentes de configuración (igual que antes)
        config.getConfigSources()
                .forEach(obj -> {
                    System.out.printf("%d -> %s\n", obj.getOrdinal(), obj.getName());
                });

        // CAMBIO: Las claves ahora deben coincidir con tu microprofile-config.properties
        // Helidon usa el estándar javax.sql para DataSources
        String urlKey = "javax.sql.DataSource.AuthorsDS.dataSource.url";
        String portKey = "server.port";

        String url = config.getOptionalValue(urlKey, String.class).orElse("No definida");
        Integer puerto = config.getOptionalValue(portKey, Integer.class).orElse(0);

        System.out.println("-----------------------");
        System.out.printf("URL DB: %s%n", url);
        System.out.printf("Puerto: %d%n", puerto);

        return "ok: " + puerto;
    }
}