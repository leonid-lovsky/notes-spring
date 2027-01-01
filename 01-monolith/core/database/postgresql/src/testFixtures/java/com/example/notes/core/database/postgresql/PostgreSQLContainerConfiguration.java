package com.example.notes.core.database.postgresql;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

@TestConfiguration(proxyBeanMethods = false)
public class PostgreSQLContainerConfiguration {

    private static final String IMAGE = "postgres:18";

    @Bean
    @ServiceConnection
    PostgreSQLContainer postgresqlContainer() {
        DockerImageName image = DockerImageName.parse(IMAGE);
        return new PostgreSQLContainer(image);
    }
}
