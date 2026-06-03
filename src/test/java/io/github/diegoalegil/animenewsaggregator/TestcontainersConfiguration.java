package io.github.diegoalegil.animenewsaggregator;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.postgresql.PostgreSQLContainer;

/**
 * Provides a real PostgreSQL instance for integration tests. The pinned image
 * matches the one used in docker-compose, and {@link ServiceConnection} wires
 * the container's JDBC connection details into the Spring context.
 */
@TestConfiguration(proxyBeanMethods = false)
public class TestcontainersConfiguration {

    static final String POSTGRES_IMAGE = "postgres:18.2-alpine";

    // A single container instance shared across every test context (kept alive by
    // the Spring context cache) so the whole suite uses one database, not one per
    // context. This keeps the build light on Docker resources.
    private static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer(POSTGRES_IMAGE);

    @Bean
    @ServiceConnection
    PostgreSQLContainer postgresContainer() {
        return POSTGRES;
    }
}
