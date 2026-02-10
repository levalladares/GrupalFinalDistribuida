package com.programacion.distribuida.authors.config;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.context.Initialized;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import javax.sql.DataSource; // OJO: Es javax.sql, no jakarta
import org.flywaydb.core.Flyway;

@ApplicationScoped
public class MigrationService {

    @Inject
    @Named("AuthorsDS") // Debe coincidir con el nombre en microprofile-config.properties
    DataSource dataSource;

    // Este método se ejecuta automáticamente cuando arranca la aplicación
    public void init(@Observes @Initialized(ApplicationScoped.class) Object init) {
        System.out.println("🚀 Iniciando migración de base de datos con Flyway...");

        try {
            Flyway flyway = Flyway.configure()
                    .dataSource(dataSource)
                    .baselineOnMigrate(true) // Si la BD ya existe, asume que está en la versión base
                    .load();

            flyway.migrate();
            System.out.println("✅ Migración completada exitosamente.");
        } catch (Exception e) {
            System.err.println("❌ Error durante la migración: " + e.getMessage());
            e.printStackTrace();
            // Opcional: lanzar RuntimeException si quieres que la app falle al inicio si la BD falla
        }
    }
}
