package com.example.notes.core.web.rest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.client.RestTestClient;

import java.util.Locale;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

public abstract class APITests {

    private static final String NOTES_URL = "/api/notes";
    private static final String USERS_URL = "/api/users";
    private static final String USER_URL = "/api/user";
    private static final String USERNAME_URL = "/api/user/username";
    private static final String PASSWORD_URL = "/api/user/password";
    private static final String CONTENT = "Купить молоко 😀\n  <b>сегодня</b>";
    private static final String OTHER_CONTENT = "Купить хлеб";
    private static final String THIRD_CONTENT = "Купить сыр";

    private TestAPI api;

    @BeforeEach
    void openAPI(@LocalServerPort int port) {
        this.api = TestAPI.onPort(port);
    }

    @Test
    void userSignsUpAndReadsTheAccount() {
        String username = TestAPI.uniqueUsername();

        RestTestClient.ResponseSpec creation = this.api.post(USERS_URL, Map.of("username", username, "password", TestAPI.PASSWORD));
        TestUser createdUser = TestAPI.bodyOf(creation, TestUser.class);
        RestTestClient.ResponseSpec reading = this.api.signedInAs(username, TestAPI.PASSWORD).get(USER_URL);
        TestUser user = TestAPI.bodyOf(reading, TestUser.class);

        creation.expectStatus().isCreated().expectHeader().location(USER_URL);
        assertThat(createdUser.username()).isEqualTo(username);
        assertThat(user).isEqualTo(createdUser);
    }

    @Test
    void takenUsernameIsAConflict() {
        String username = this.api.signUp();
        String sameUsername = username.toUpperCase(Locale.ROOT);

        RestTestClient.ResponseSpec response = this.api.post(USERS_URL, Map.of("username", sameUsername, "password", TestAPI.PASSWORD));

        expectProblem(response, HttpStatus.CONFLICT, "signup.username.taken", "Username " + sameUsername + " is already taken");
    }

    @Test
    void brokenRuleIsNamed() {
        RestTestClient.ResponseSpec response = this.api.post(USERS_URL, Map.of("username", "-Bob", "password", TestAPI.PASSWORD));

        expectProblem(response, HttpStatus.BAD_REQUEST, "username.first-letter", "Username must start with a Latin letter");
    }

    @Test
    void missingFieldIsRefused() {
        RestTestClient.ResponseSpec response = this.api.post(USERS_URL, Map.of("username", "Bob"));

        response.expectStatus().isBadRequest().expectHeader().contentType(MediaType.APPLICATION_PROBLEM_JSON);
    }

    @Test
    void wrongCredentialsAreRefused() {
        String username = this.api.signUp();

        RestTestClient.ResponseSpec response = this.api.signedInAs(username, TestAPI.OTHER_PASSWORD).get(NOTES_URL);

        response.expectHeader().exists(HttpHeaders.WWW_AUTHENTICATE);
        expectProblem(response, HttpStatus.UNAUTHORIZED, "login.error", "Could not sign in. Check the username and the password.");
    }

    @Test
    void notesAreReadOnlyWithCredentials() {
        this.api.get(NOTES_URL).expectStatus().isUnauthorized();
    }

    @Test
    void createdNoteIsReadAsItWasSent() {
        TestAPI user = this.api.signUpAndSignIn();

        TestNote createdNote = user.createNote(CONTENT);
        TestNote note = user.readNote(createdNote.id());

        assertThat(createdNote.content()).isEqualTo(CONTENT);
        assertThat(note).isEqualTo(createdNote);
        assertThat(notesOf(user)).containsExactly(createdNote);
    }

    @Test
    void forbiddenCharacterIsRefused() {
        TestAPI user = this.api.signUpAndSignIn();

        RestTestClient.ResponseSpec response = user.post(NOTES_URL, Map.of("content", "\u0000"));

        expectProblem(response, HttpStatus.BAD_REQUEST, "note.content.characters", "Text contains a character that cannot be stored");
    }

    @Test
    void updatedNoteHasANewVersion() {
        TestAPI user = this.api.signUpAndSignIn();
        TestNote note = user.createNote(CONTENT);

        RestTestClient.ResponseSpec response = user.put(urlOf(note), Map.of("version", note.version(), "content", OTHER_CONTENT));
        TestNote updatedNote = TestAPI.bodyOf(response, TestNote.class);

        response.expectStatus().isOk();
        assertThat(updatedNote.id()).isEqualTo(note.id());
        assertThat(updatedNote.content()).isEqualTo(OTHER_CONTENT);
        assertThat(updatedNote.version()).isGreaterThan(note.version());
        assertThat(user.readNote(note.id())).isEqualTo(updatedNote);
    }

    @Test
    void textOverAnOlderVersionBecomesANewNote() {
        TestAPI user = this.api.signUpAndSignIn();
        TestNote note = user.createNote(CONTENT);
        user.put(urlOf(note), Map.of("version", note.version(), "content", OTHER_CONTENT));

        RestTestClient.ResponseSpec response = user.put(urlOf(note), Map.of("version", note.version(), "content", THIRD_CONTENT));
        TestNote separateNote = TestAPI.bodyOf(response, TestNote.class);

        response.expectStatus().isCreated().expectHeader().location(urlOf(separateNote));
        assertThat(separateNote.id()).isNotEqualTo(note.id());
        assertThat(separateNote.content()).isEqualTo(THIRD_CONTENT);
        assertThat(user.readNote(note.id()).content()).isEqualTo(OTHER_CONTENT);
    }

    @Test
    void deletedNoteIsNotFound() {
        TestAPI user = this.api.signUpAndSignIn();
        TestNote note = user.createNote(CONTENT);

        user.delete(urlOf(note)).expectStatus().isNoContent();

        user.get(urlOf(note)).expectStatus().isNotFound();
        user.delete(urlOf(note)).expectStatus().isNotFound();
        assertThat(notesOf(user)).isEmpty();
    }

    @Test
    void noteOfAnotherUserIsNotFound() {
        TestAPI user = this.api.signUpAndSignIn();
        TestAPI otherUser = this.api.signUpAndSignIn();
        TestNote note = user.createNote(CONTENT);

        otherUser.get(urlOf(note)).expectStatus().isNotFound();
        otherUser.put(urlOf(note), Map.of("version", note.version(), "content", OTHER_CONTENT)).expectStatus().isNotFound();
        otherUser.delete(urlOf(note)).expectStatus().isNotFound();

        assertThat(notesOf(otherUser)).isEmpty();
        assertThat(user.readNote(note.id())).isEqualTo(note);
    }

    @Test
    void invalidIdentifierIsRefused() {
        TestAPI user = this.api.signUpAndSignIn();

        user.get(NOTES_URL + "/1").expectStatus().isBadRequest().expectHeader().contentType(MediaType.APPLICATION_PROBLEM_JSON);
        user.get(NOTES_URL + "/" + UUID.randomUUID()).expectStatus().isNotFound().expectHeader().contentType(MediaType.APPLICATION_PROBLEM_JSON);
    }

    @Test
    void renamedUserSignsInWithTheNewUsername() {
        String username = this.api.signUp();
        String newUsername = TestAPI.uniqueUsername();

        this.api.signedInAs(username, TestAPI.PASSWORD).put(USERNAME_URL, Map.of("username", newUsername)).expectStatus().isOk();

        this.api.signedInAs(username, TestAPI.PASSWORD).get(USER_URL).expectStatus().isUnauthorized();
        this.api.signedInAs(newUsername, TestAPI.PASSWORD).get(USER_URL).expectStatus().isOk();
    }

    @Test
    void passwordIsChangedOnlyWithTheCurrentOne() {
        String username = this.api.signUp();
        TestAPI user = this.api.signedInAs(username, TestAPI.PASSWORD);

        RestTestClient.ResponseSpec refusal = user.put(PASSWORD_URL, Map.of("currentPassword", TestAPI.OTHER_PASSWORD, "newPassword", TestAPI.OTHER_PASSWORD));
        user.put(PASSWORD_URL, Map.of("currentPassword", TestAPI.PASSWORD, "newPassword", TestAPI.OTHER_PASSWORD)).expectStatus().isOk();

        expectProblem(refusal, HttpStatus.BAD_REQUEST, "password.wrong", "The current password is wrong");
        user.get(USER_URL).expectStatus().isUnauthorized();
        this.api.signedInAs(username, TestAPI.OTHER_PASSWORD).get(USER_URL).expectStatus().isOk();
    }

    @Test
    void deletedUserCannotSignIn() {
        TestAPI user = this.api.signUpAndSignIn();
        user.createNote(CONTENT);

        user.delete(USER_URL).expectStatus().isNoContent();

        user.get(NOTES_URL).expectStatus().isUnauthorized();
    }

    @Test
    void apiIsDescribed() {
        RestTestClient.ResponseSpec response = this.api.get("/api/docs");
        String description = TestAPI.bodyOf(response, String.class);

        response.expectStatus().isOk();
        assertThat(description).contains("/api/notes/{noteId}", "/api/user/password");
    }

    private static void expectProblem(RestTestClient.ResponseSpec response, HttpStatus status, String code, String detail) {
        TestProblem expected = new TestProblem(status.value(), detail, code);
        TestProblem problem = TestAPI.bodyOf(response, TestProblem.class);
        response.expectStatus().isEqualTo(status).expectHeader().contentType(MediaType.APPLICATION_PROBLEM_JSON);
        assertThat(problem).isEqualTo(expected);
    }

    private static TestNote[] notesOf(TestAPI user) {
        RestTestClient.ResponseSpec response = user.get(NOTES_URL);
        return TestAPI.bodyOf(response, TestNote[].class);
    }

    private static String urlOf(TestNote note) {
        return NOTES_URL + "/" + note.id();
    }
}
