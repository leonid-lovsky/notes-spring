package com.example.notes;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureTestRestTemplate;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mongodb.MongoDBContainer;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, useMainMethod = SpringBootTest.UseMainMethod.ALWAYS)
@AutoConfigureTestRestTemplate
@Testcontainers
class MongoDBMainMethodTests {

    @Container
    private static final MongoDBContainer SERVER = new MongoDBContainer("mongo:8.0")
        .withEnv("MONGO_INITDB_ROOT_USERNAME", "notes")
        .withEnv("MONGO_INITDB_ROOT_PASSWORD", "notes");

    @Autowired
    private TestRestTemplate restTemplate;

    @DynamicPropertySource
    static void address(DynamicPropertyRegistry registry) {
        registry.add("spring.mongodb.host", SERVER::getHost);
        registry.add("spring.mongodb.port", SERVER::getFirstMappedPort);
    }

    @Test
    void applicationStartsAsItsUserStartsIt() {
        ResponseEntity<String> response = this.restTemplate.getForEntity("/", String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).contains("Welcome");
    }
}
