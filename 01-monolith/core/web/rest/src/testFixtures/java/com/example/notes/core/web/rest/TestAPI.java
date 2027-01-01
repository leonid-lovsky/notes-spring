package com.example.notes.core.web.rest;

import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.client.RestTestClient;

import java.util.Map;
import java.util.Objects;
import java.util.UUID;

record TestAPI(RestTestClient client) {

    static final String PASSWORD = "correct horse";
    static final String OTHER_PASSWORD = "wrong horse";

    static TestAPI onPort(int port) {
        RestTestClient client = RestTestClient.bindToServer().baseUrl("http://localhost:" + port).build();
        return new TestAPI(client);
    }

    static String uniqueUsername() {
        String uniquePart = UUID.randomUUID().toString().substring(0, 8);
        return "Bob-" + uniquePart;
    }

    String signUp() {
        String username = uniqueUsername();
        this.post("/api/users", Map.of("username", username, "password", PASSWORD)).expectStatus().isCreated();
        return username;
    }

    TestAPI signedInAs(String username, String password) {
        RestTestClient signedInClient = this.client.mutate().defaultHeaders(headers -> headers.setBasicAuth(username, password)).build();
        return new TestAPI(signedInClient);
    }

    TestAPI signUpAndSignIn() {
        String username = this.signUp();
        return this.signedInAs(username, PASSWORD);
    }

    RestTestClient.ResponseSpec get(String url) {
        return this.client.get().uri(url).exchange();
    }

    RestTestClient.ResponseSpec post(String url, Object requestBody) {
        return this.client.post().uri(url).contentType(MediaType.APPLICATION_JSON).body(requestBody).exchange();
    }

    RestTestClient.ResponseSpec put(String url, Object requestBody) {
        return this.client.put().uri(url).contentType(MediaType.APPLICATION_JSON).body(requestBody).exchange();
    }

    RestTestClient.ResponseSpec delete(String url) {
        return this.client.delete().uri(url).exchange();
    }

    TestNote createNote(String content) {
        RestTestClient.ResponseSpec response = this.post("/api/notes", Map.of("content", content));
        response.expectStatus().isCreated();
        return bodyOf(response, TestNote.class);
    }

    TestNote readNote(UUID noteId) {
        RestTestClient.ResponseSpec response = this.get("/api/notes/" + noteId);
        response.expectStatus().isOk();
        return bodyOf(response, TestNote.class);
    }

    static <T> T bodyOf(RestTestClient.ResponseSpec response, Class<T> type) {
        T responseBody = response.expectBody(type).returnResult().getResponseBody();
        return Objects.requireNonNull(responseBody);
    }
}
