package com.example.notes.user.domain;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class UserTests {

    private static final Instant CREATED = Instant.parse("2026-12-19T10:15:30.123Z");
    private static final UserId USER_ID = new UserId(UUID.fromString("7f3c1d1e-5a55-4d0c-9b1e-2f6d3a8c4b10"));
    private static final User USER = new User(USER_ID, new Username("Bob"), new UserCreatedAt(CREATED));

    @Test
    void renamedUserStaysTheSameUser() {
        UserUpdatedAt updatedAt = new UserUpdatedAt(CREATED.plusSeconds(1));
        Username newUsername = new Username("Alice");

        User renamedUser = USER.withUsername(newUsername, updatedAt);

        assertThat(renamedUser).isEqualTo(USER);
        assertThat(renamedUser.username()).isEqualTo(newUsername);
        assertThat(renamedUser.updatedAt()).isEqualTo(updatedAt);
        assertThat(renamedUser.createdAt()).isEqualTo(USER.createdAt());
        assertThat(USER.username()).isEqualTo(new Username("Bob"));
    }

    @Test
    void clockSetBackDoesNotTurnBackTheDate() {
        UserUpdatedAt earlier = new UserUpdatedAt(CREATED.minusSeconds(1));

        User updatedUser = USER.withUpdatedAt(earlier);

        assertThat(updatedUser.updatedAt()).isEqualTo(USER.updatedAt());
    }

    @Test
    void userIsNotUpdatedBeforeItsCreation() {
        UserUpdatedAt earlier = new UserUpdatedAt(CREATED.minusSeconds(1));

        assertThatThrownBy(() -> new User(USER_ID, USER.username(), USER.version(), USER.createdAt(), earlier)).isInstanceOf(IllegalArgumentException.class);
    }
}
