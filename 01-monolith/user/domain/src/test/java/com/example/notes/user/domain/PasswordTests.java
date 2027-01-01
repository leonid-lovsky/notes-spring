package com.example.notes.user.domain;

import com.example.notes.core.exception.ValidationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PasswordTests {

    private static final int LONGEST = 64;

    @ParameterizedTest
    @ValueSource(strings = {"12345678", "correct horse", "  spaces  ", "!\"#$%&'()*+,-./:;<=>?@[]^_`{|}~"})
    void validPasswordIsKeptAsTyped(String text) {
        Password password = new Password(text);

        assertThat(password.value()).isEqualTo(text);
    }

    @ParameterizedTest
    @CsvSource({
        "'', password.required",
        "'         ', password.required",
        "1234567, password.too-short",
        "правильный пароль, password.characters"
    })
    void brokenRuleIsNamed(String text, String messageKey) {
        assertThatThrownBy(() -> new Password(text)).isInstanceOf(ValidationException.class).hasMessage(messageKey);
    }

    @Test
    void longestPasswordIsAccepted() {
        String longest = "a".repeat(LONGEST);
        String tooLong = "a".repeat(LONGEST + 1);

        assertThat(new Password(longest).value()).isEqualTo(longest);
        assertThatThrownBy(() -> new Password(tooLong)).isInstanceOf(ValidationException.class).hasMessage("password.too-long");
    }

    @Test
    void passwordAndItsHashAreHidden() {
        Password password = new Password("correct horse");
        PasswordHash passwordHash = new PasswordHash("{noop}correct horse");

        assertThat(password.toString()).doesNotContain("horse");
        assertThat(passwordHash.toString()).doesNotContain("horse");
    }
}
