package com.example.notes.user.web.rest;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.json.JsonTest;
import org.springframework.boot.test.json.JacksonTester;
import org.springframework.boot.test.json.JsonContent;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@JsonTest
class UserJSONTests {

    private static final UUID USER_ID = UUID.fromString("7f3c1d1e-5a55-4d0c-9b1e-2f6d3a8c4b10");
    private static final Instant CREATED_AT = Instant.parse("2026-12-19T10:15:30.123Z");

    @Autowired
    private JacksonTester<UserResponse> responses;

    @Autowired
    private JacksonTester<CreateUserRequest> requests;

    @Test
    void responseIsWritten() throws Exception {
        UserResponse response = new UserResponse(USER_ID, "Bob", CREATED_AT, CREATED_AT);

        JsonContent<UserResponse> json = this.responses.write(response);

        assertThat(json).isStrictlyEqualToJson("""
            {
                "id": "7f3c1d1e-5a55-4d0c-9b1e-2f6d3a8c4b10",
                "username": "Bob",
                "createdAt": "2026-12-19T10:15:30.123Z",
                "updatedAt": "2026-12-19T10:15:30.123Z"
            }
            """);
    }

    @Test
    void requestIsRead() throws Exception {
        CreateUserRequest expected = new CreateUserRequest("Bob", "correct horse");

        assertThat(this.requests.parse("{\"username\":\"Bob\",\"password\":\"correct horse\"}")).isEqualTo(expected);
    }

    @Test
    void usernameAndPasswordAreHidden() {
        UserResponse response = new UserResponse(USER_ID, "Bob", CREATED_AT, CREATED_AT);
        CreateUserRequest createRequest = new CreateUserRequest("Bob", "correct horse");
        UpdateUsernameRequest usernameRequest = new UpdateUsernameRequest("Bob");
        UpdatePasswordRequest passwordRequest = new UpdatePasswordRequest("correct horse", "wrong horse");

        assertThat(response.toString()).doesNotContain("Bob");
        assertThat(createRequest.toString()).doesNotContain("Bob").doesNotContain("horse");
        assertThat(usernameRequest.toString()).doesNotContain("Bob");
        assertThat(passwordRequest.toString()).doesNotContain("horse");
    }
}
