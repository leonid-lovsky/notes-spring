package com.example.notes.user.domain;

import org.junit.jupiter.api.Test;

import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThat;

class NormalizedUsernameTests {

    @Test
    void languageOfTheMachineChangesNothing() {
        Locale originalLocale = Locale.getDefault();
        try {
            Locale turkish = Locale.forLanguageTag("tr");
            Locale.setDefault(turkish);

            NormalizedUsername normalizedUsername = new NormalizedUsername("IVAN");

            assertThat(normalizedUsername.value()).isEqualTo("ivan");
        } finally {
            Locale.setDefault(originalLocale);
        }
    }
}
