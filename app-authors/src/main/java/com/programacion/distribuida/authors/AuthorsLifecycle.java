package com.programacion.distribuida.authors;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.context.Destroyed;
import jakarta.enterprise.context.Initialized;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;
import jakarta.json.Json;
import jakarta.json.JsonObject;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.net.InetAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.UUID;
import java.util.logging.Logger;

@ApplicationScoped
public class AuthorsLifecycle {

    private static final Logger LOGGER = Logger.getLogger(AuthorsLifecycle.class.getName());

    @Inject
    @ConfigProperty(name = "consul.host", defaultValue = "127.0.0.1")
    String consulHost;

    @Inject
    @ConfigProperty(name = "consul.port", defaultValue = "8500")
    Integer consulPort;

    @Inject
    @ConfigProperty(name = "server.port", defaultValue = "8070") // OJO: Cambiado de quarkus.http.port
    Integer appPort;

    private String serviceId;
    private HttpClient httpClient;

    @PostConstruct
    public void initClient() {
        // Inicializamos el cliente HTTP nativo de Java 21
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();
    }

    // Se ejecuta cuando la aplicación arranca
    public void init(@Observes @Initialized(ApplicationScoped.class) Object init) {
        LOGGER.info("🚀 Iniciando AuthorsLifecycle (Helidon)...");

        try {
            serviceId = UUID.randomUUID().toString();
            String ipAddress = InetAddress.getLocalHost().getHostAddress();
            String baseUrl = String.format("http://%s:%d", consulHost, consulPort);

            // 1. Construir el JSON de registro usando Jakarta JSON
            JsonObject checkOptions = Json.createObjectBuilder()
                    .add("HTTP", String.format("http://%s:%d/ping", ipAddress, appPort)) // Asegúrate de tener un endpoint /ping
                    .add("Interval", "10s")
                    .add("DeregisterCriticalServiceAfter", "20s")
                    .build();

            JsonObject registrationPayload = Json.createObjectBuilder()
                    .add("ID", serviceId)
                    .add("Name", "app-authors")
                    .add("Address", ipAddress)
                    .add("Port", appPort)
                    .add("Check", checkOptions)
                    .build();

            // 2. Enviar petición PUT a Consul
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + "/v1/agent/service/register"))
                    .header("Content-Type", "application/json")
                    .PUT(HttpRequest.BodyPublishers.ofString(registrationPayload.toString()))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                LOGGER.info("✅ Servicio Authors registrado en Consul con ID: " + serviceId);
            } else {
                LOGGER.severe("❌ Fallo al registrar en Consul: " + response.body());
            }

        } catch (Exception e) {
            LOGGER.severe("❌ Error conectando con Consul: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Se ejecuta cuando la aplicación se detiene
    public void stop(@Observes @Destroyed(ApplicationScoped.class) Object init) {
        LOGGER.info("🛑 Deteniendo AuthorsLifecycle...");

        if (serviceId == null) return;

        try {
            String baseUrl = String.format("http://%s:%d", consulHost, consulPort);

            // Petición PUT para des-registrar
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + "/v1/agent/service/deregister/" + serviceId))
                    .PUT(HttpRequest.BodyPublishers.noBody())
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                LOGGER.info("✅ Servicio Authors des-registrado de Consul.");
            } else {
                LOGGER.warning("⚠️ No se pudo des-registrar de Consul: " + response.body());
            }

        } catch (Exception e) {
            LOGGER.severe("Error al des-registrar: " + e.getMessage());
        }
    }
}