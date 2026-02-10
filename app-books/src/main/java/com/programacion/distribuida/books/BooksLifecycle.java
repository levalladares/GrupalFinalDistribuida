package com.programacion.distribuida.books;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.context.Destroyed;
import jakarta.enterprise.context.Initialized;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;
import org.eclipse.microprofile.config.inject.ConfigProperty;

// Usamos librerías nativas de Java para no depender de Vert.x
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.UUID;

@ApplicationScoped
public class BooksLifecycle {

    @Inject
    @ConfigProperty(name = "server.port", defaultValue = "8080")
    private int serverPort;

    @Inject
    @ConfigProperty(name = "consul.host", defaultValue = "localhost")
    private String consulHost;

    @Inject
    @ConfigProperty(name = "consul.port", defaultValue = "8500")
    private int consulPort;

    private String serviceId;

    // 1. Reemplazo de StartupEvent (Quarkus) -> @Initialized (Jakarta)
    public void init(@Observes @Initialized(ApplicationScoped.class) Object init) {
        System.out.println("... Iniciando BooksLifecycle (Helidon) ...");
        // Generamos un ID único para esta instancia
        serviceId = "app-books-" + UUID.randomUUID().toString().substring(0, 8);
        registerService();
    }

    // 2. Reemplazo de ShutdownEvent (Quarkus) -> @Destroyed (Jakarta)
    public void stop(@Observes @Destroyed(ApplicationScoped.class) Object init) {
        System.out.println("... Deteniendo BooksLifecycle ...");
        deregisterService();
    }

    // 3. Registro Manual en Consul (Sin Vert.x)
    private void registerService() {
        // Creamos el JSON a mano para no complicarnos con librerías
        String json = String.format("""
            {
              "ID": "%s",
              "Name": "app-books",
              "Address": "localhost",
              "Port": %d,
              "Check": {
                "HTTP": "http://localhost:%d/books",
                "Interval": "10s",
                "DeregisterCriticalServiceAfter": "20s"
              }
            }
            """, serviceId, serverPort, serverPort);

        try {
            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("http://" + consulHost + ":" + consulPort + "/v1/agent/service/register"))
                    .header("Content-Type", "application/json")
                    .PUT(HttpRequest.BodyPublishers.ofString(json))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                System.out.println(">> Service app-books registrado en Consul con ID: " + serviceId);
            } else {
                System.err.println("!! Error registrando en Consul. Código: " + response.statusCode());
            }
        } catch (Exception e) {
            System.err.println("!! Error conectando con Consul: " + e.getMessage());
        }
    }

    private void deregisterService() {
        try {
            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("http://" + consulHost + ":" + consulPort + "/v1/agent/service/deregister/" + serviceId))
                    .PUT(HttpRequest.BodyPublishers.noBody())
                    .build();

            client.send(request, HttpResponse.BodyHandlers.ofString());
            System.out.println("<< Service app-books eliminado de Consul");
        } catch (Exception e) {
            System.err.println("!! Error desregistrando de Consul: " + e.getMessage());
        }
    }
}