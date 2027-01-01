package com.example.notes.user.domain;

import com.example.notes.core.exception.ValidationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class UsernameTests {

    @ParameterizedTest
    @ValueSource(strings = {"B", "Bob", "bob-1", "Bob-the-Builder", "abcdefghijklmnopqrstuvwxyz-12345"})
    void validUsernameIsKeptAsTyped(String text) {
        Username username = new Username(text);

        assertThat(username.value()).isEqualTo(text);
    }

    @ParameterizedTest
    @CsvSource({
        "'', username.required",
        "'   ', username.required",
        "abcdefghijklmnopqrstuvwxyz-123456, username.too-long",
        "Боб, username.characters",
        "Bob Smith, username.characters",
        "1Bob, username.first-letter",
        "-Bob, username.first-letter",
        "Bob--Smith, username.double-hyphen",
        "Bob-, username.last-hyphen"
    })
    void brokenRuleIsNamed(String text, String messageKey) {
        assertThatThrownBy(() -> new Username(text)).isInstanceOf(ValidationException.class).hasMessage(messageKey);
    }

    @Test
    void usernameIsHidden() {
        Username username = new Username("Bob");

        assertThat(username.toString()).doesNotContain("Bob");
    }

    @Test
    void usernamesInAnotherCaseAreNormalizedAlike() {
        Username username = new Username("Bob");
        Username sameUsername = new Username("BOB");

        assertThat(username).isNotEqualTo(sameUsername);
        assertThat(username.normalized()).isEqualTo(sameUsername.normalized());
    }
}
