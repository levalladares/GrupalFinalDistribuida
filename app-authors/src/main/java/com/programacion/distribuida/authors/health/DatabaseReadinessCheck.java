package com.programacion.distribuida.authors.health;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.health.HealthCheck;
import org.eclipse.microprofile.health.HealthCheckResponse;
import org.eclipse.microprofile.health.Readiness;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

@Readiness
@ApplicationScoped
public class DatabaseReadinessCheck implements HealthCheck {

    @Inject
    DataSource dataSource;

    @Override
    public HealthCheckResponse call() {
        try (Connection conn = dataSource.getConnection()) {
            boolean isUp = conn.isValid(1);
            return HealthCheckResponse.named("Database Check")
                    .status(isUp)
                    .withData("server", "dbserver")
                    .build();
        } catch (SQLException e) {
            return HealthCheckResponse.named("Database Check")
                    .down()
                    .withData("error", e.getMessage())
                    .build();
        }
    }
}