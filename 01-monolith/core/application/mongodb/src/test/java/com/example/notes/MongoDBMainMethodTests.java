package com.example.notes;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mongodb.MongoDBContainer;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, useMainMethod = SpringBootTest.UseMainMethod.ALWAYS)
@AutoConfigureRestTestClient
@Testcontainers
class MongoDBMainMethodTests {

    @Container
    private static final MongoDBContainer SERVER = new MongoDBContainer("mongo:8.0")
        .withEnv("MONGO_INITDB_ROOT_USERNAME", "notes")
        .withEnv("MONGO_INITDB_ROOT_PASSWORD", "notes");

    @Autowired
    private RestTestClient restTestClient;

    @DynamicPropertySource
    static void address(DynamicPropertyRegistry registry) {
        registry.add("spring.mongodb.host", SERVER::getHost);
        registry.add("spring.mongodb.port", SERVER::getFirstMappedPort);
    }

    @Test
    void applicationStartsAsItsUserStartsIt() {
        this.restTestClient.get().uri("/").exchange()
            .expectStatus().isOk()
            .expectBody(String.class).value(page -> assertThat(page).contains("Welcome"));
    }
}
