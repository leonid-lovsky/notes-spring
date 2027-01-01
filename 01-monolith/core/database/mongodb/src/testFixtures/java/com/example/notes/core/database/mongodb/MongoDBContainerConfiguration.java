package com.example.notes.core.database.mongodb;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.mongodb.MongoDBContainer;
import org.testcontainers.utility.DockerImageName;

@TestConfiguration(proxyBeanMethods = false)
public class MongoDBContainerConfiguration {

    private static final String IMAGE = "mongo:8.0";

    @Bean
    @ServiceConnection
    MongoDBContainer mongoDBContainer() {
        DockerImageName image = DockerImageName.parse(IMAGE);
        return new MongoDBContainer(image);
    }
}
