package com.example.notes.core.database.mysql;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.mysql.MySQLContainer;
import org.testcontainers.utility.DockerImageName;

@TestConfiguration(proxyBeanMethods = false)
public class MySQLContainerConfiguration {

    private static final String IMAGE = "mysql:9.7";

    @Bean
    @ServiceConnection
    MySQLContainer mysqlContainer() {
        DockerImageName image = DockerImageName.parse(IMAGE);
        return new MySQLContainer(image);
    }
}
