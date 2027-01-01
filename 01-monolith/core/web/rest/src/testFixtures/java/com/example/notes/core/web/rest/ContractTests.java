package com.example.notes.core.web.rest;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.util.Map;
import java.util.UUID;

import static io.restassured.RestAssured.given;
import static io.restassured.RestAssured.preemptive;
import static org.hamcrest.Matchers.aMapWithSize;
import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.matchesPattern;

public abstract class ContractTests {

    private static final String PASSWORD = "correct horse";
    private static final String CONTENT = "Купить молоко 😀";
    private static final String UUID_PATTERN = "[0-9a-f]{8}(-[0-9a-f]{4}){3}-[0-9a-f]{12}";
    private static final String UTC_PATTERN = "\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}(\\.\\d{1,3})?Z";
    private static final String PROBLEM_JSON = "application/problem+json";

    private RequestSpecification visitor;

    @BeforeEach
    void openAPI(@LocalServerPort int port) {
        this.visitor = new RequestSpecBuilder().setPort(port).setContentType(ContentType.JSON).build();
    }

    @Test
    void userHasTheseFieldsAndNoPassword() {
        String username = uniqueUsername();

        given().spec(this.visitor).body(Map.of("username", username, "password", PASSWORD))
            .when().post("/api/users")
            .then().statusCode(201)
            .contentType(ContentType.JSON)
            .header("Location", equalTo("/api/user"))
            .body("$", aMapWithSize(4))
            .body("id", matchesPattern(UUID_PATTERN))
            .body("username", equalTo(username))
            .body("createdAt", matchesPattern(UTC_PATTERN))
            .body("updatedAt", matchesPattern(UTC_PATTERN));
    }

    @Test
    void noteHasTheseFields() {
        RequestSpecification user = signUpAndSignIn();

        String noteId = given().spec(user).body(Map.of("content", CONTENT))
            .when().post("/api/notes")
            .then().statusCode(201)
            .body("$", aMapWithSize(5))
            .body("id", matchesPattern(UUID_PATTERN))
            .body("version", equalTo(0))
            .body("content", equalTo(CONTENT))
            .body("createdAt", matchesPattern(UTC_PATTERN))
            .body("updatedAt", matchesPattern(UTC_PATTERN))
            .extract().path("id");

        given().spec(user)
            .when().get("/api/notes")
            .then().statusCode(200)
            .body("$", hasSize(1))
            .body("id", hasItem(noteId));
    }

    @Test
    void createdNoteNamesItsAddress() {
        RequestSpecification user = signUpAndSignIn();

        String location = given().spec(user).body(Map.of("content", CONTENT))
            .when().post("/api/notes")
            .then().extract().header("Location");

        given().spec(user)
            .when().get(location)
            .then().statusCode(200)
            .body("content", equalTo(CONTENT));
    }

    @Test
    void deletionAnswersWithoutABody() {
        RequestSpecification user = signUpAndSignIn();
        String location = given().spec(user).body(Map.of("content", CONTENT)).post("/api/notes").header("Location");

        given().spec(user)
            .when().delete(location)
            .then().statusCode(204)
            .body(equalTo(""));
    }

    @Test
    void brokenRuleIsAProblem() {
        given().spec(this.visitor).body(Map.of("username", "-Bob", "password", PASSWORD))
            .when().post("/api/users")
            .then().statusCode(400)
            .contentType(PROBLEM_JSON)
            .body("status", equalTo(400))
            .body("title", equalTo("Bad Request"))
            .body("code", equalTo("username.first-letter"))
            .body("detail", equalTo("Username must start with a Latin letter"));
    }

    @Test
    void missingNoteIsAProblem() {
        RequestSpecification user = signUpAndSignIn();

        given().spec(user)
            .when().get("/api/notes/{noteId}", UUID.randomUUID())
            .then().statusCode(404)
            .contentType(PROBLEM_JSON)
            .body("status", equalTo(404))
            .body("title", equalTo("Not Found"));
    }

    @Test
    void unreadableRequestIsAProblem() {
        given().spec(this.visitor).body("{")
            .when().post("/api/users")
            .then().statusCode(400)
            .contentType(PROBLEM_JSON);
    }

    @Test
    void unauthorizedRequestIsAskedForBasic() {
        given().spec(this.visitor)
            .when().get("/api/notes")
            .then().statusCode(401)
            .contentType(PROBLEM_JSON)
            .header("WWW-Authenticate", equalTo("Basic realm=\"notes\""))
            .body("code", equalTo("login.error"));
    }

    @Test
    void sessionIsNeverStarted() {
        RequestSpecification user = signUpAndSignIn();

        given().spec(user)
            .when().get("/api/user")
            .then().statusCode(200)
            .cookies(Map.of())
            .header("Cache-Control", endsWith("must-revalidate"));
    }

    private RequestSpecification signUpAndSignIn() {
        String username = uniqueUsername();
        given().spec(this.visitor).body(Map.of("username", username, "password", PASSWORD)).post("/api/users").then().statusCode(201);
        return new RequestSpecBuilder().addRequestSpecification(this.visitor).setAuth(preemptive().basic(username, PASSWORD)).build();
    }

    private static String uniqueUsername() {
        String uniquePart = UUID.randomUUID().toString().substring(0, 8);
        return "Bob-" + uniquePart;
    }
}
