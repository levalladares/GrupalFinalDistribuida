package com.programacion.distribuida;

import io.helidon.config.Config;
import io.helidon.dbclient.DbClient;
import io.helidon.http.media.jsonb.JsonbSupport;
import io.helidon.http.media.jsonp.JsonpSupport;
import io.helidon.webserver.WebServer;
import io.helidon.webserver.http.ServerRequest;
import io.helidon.webserver.http.ServerResponse;
import jakarta.json.Json;
import jakarta.json.JsonBuilderFactory;
import jakarta.json.JsonObject;

import java.time.LocalDateTime;
import java.util.Map;

public class MiApplicacionMain {

    static JsonBuilderFactory factory = Json.createBuilderFactory(Map.of());

    static DbClient dbClient;

    static void handleHola1(ServerRequest req, ServerResponse res) {
        var name = req.path().pathParameters().get("name");

        JsonObject response = factory.createObjectBuilder()
                .add("name", "Hello " + name + " ")
                .add("hechaHora", LocalDateTime.now().toString())
                .build();

        //res.send("Hola " + name + " " + LocalDateTime.now());
        res.send(response);
    }

    static void handleHola2(ServerRequest req, ServerResponse res) {
        var name = req.path().pathParameters().get("name");

        Persona p = new Persona();
        p.setName("Hola " + name);
        p.setHechaHora(LocalDateTime.now());

        //res.send("Hola " + name + " " + LocalDateTime.now());
        res.send(p);
    }

    static void handleBooks(ServerRequest req, ServerResponse res) {
        var books = dbClient.execute()
                .createQuery("select * from books")
                .execute()
                .map(row -> {
                    Book b = new Book();

                    b.setIsbn(row.column("isbn").getString());
                    b.setTitle(row.column("title").getString());

                    return b;
                })
                .toList();

        res.send(books);
    }

    static void handleBook(ServerRequest req, ServerResponse res) {
        var isbn = req.path().pathParameters().get("isbn");

        dbClient.execute()
                .createGet("select * from books where isbn = ?")
                .params(isbn)
                .execute()
                .map(row -> {
                    Book b = new Book();

                    b.setIsbn(row.column("isbn").getString());
                    b.setTitle(row.column("title").getString());

                    return b;
                })
                .ifPresentOrElse(
                        res::send,
                        () -> res.send("no encontrado")
                );
    }

    public static void main(String[] args) {

        Config config = Config.create();

        var configHttp = config.get("server");
        var configDb = config.get("db");

        //System.out.println(configDb.get("connection.url"));

        dbClient = DbClient.builder()
                .config(configDb)
                .build();

        WebServer.builder()
                //.port(8080)
                .config(configHttp)
                .mediaContext(it -> it
                        .mediaSupportsDiscoverServices(true)
                        .addMediaSupport(JsonpSupport.create())
                        .addMediaSupport(JsonbSupport.create())
                )
                .routing(it -> it
                        .get("/hola1/{name}", MiApplicacionMain::handleHola1)
                        .get("/hola2/{name}", MiApplicacionMain::handleHola2)

                        .get("/books", MiApplicacionMain::handleBooks)
                        .get("/books/{isbn}", MiApplicacionMain::handleBook)
                )
                .build()
                .start();
    }
}
