package com.example.notes;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Profile;
import org.testcontainers.mysql.MySQLContainer;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

@TestConfiguration(proxyBeanMethods = false)
class TestcontainersConfiguration {

    private static final String MYSQL_PROFILE = "mysql";
    private static final String MYSQL_IMAGE = "mysql:9.7";
    private static final String POSTGRES_PROFILE = "postgresql";
    private static final String POSTGRES_IMAGE = "postgres:18";

    @Bean
    @ServiceConnection
    @Profile(MYSQL_PROFILE)
    MySQLContainer mysqlContainer() {
        DockerImageName mysqlImage = DockerImageName.parse(MYSQL_IMAGE);
        return new MySQLContainer(mysqlImage);
    }

    @Bean
    @ServiceConnection
    @Profile(POSTGRES_PROFILE)
    PostgreSQLContainer postgresContainer() {
        DockerImageName postgresImage = DockerImageName.parse(POSTGRES_IMAGE);
        return new PostgreSQLContainer(postgresImage);
    }
}
