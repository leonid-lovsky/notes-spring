package com.example.notes.note.domain;

import com.example.notes.core.exception.ValidationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class NoteContentTests {

    private static final int LETTERS_OF_A_LONG_DOCUMENT = 300_000;

    @ParameterizedTest
    @ValueSource(strings = {"", "   ", "Buy milk", "Купить молоко 😀", "one\n\n  two\r\n\tthree", "<b>today</b>"})
    void textIsKeptAsTyped(String text) {
        NoteContent content = new NoteContent(text);

        assertThat(content.value()).isEqualTo(text);
    }

    @Test
    void textHasNoLimit() {
        String longText = "ж".repeat(LETTERS_OF_A_LONG_DOCUMENT);

        NoteContent content = new NoteContent(longText);

        assertThat(content.value()).isEqualTo(longText);
    }

    @ParameterizedTest
    @ValueSource(strings = {"\u0000", "Buy\u0000milk", "\uD83D", "Buy \uDE00"})
    void characterThatCannotBeStoredIsRefused(String text) {
        assertThatThrownBy(() -> new NoteContent(text)).isInstanceOf(ValidationException.class).hasMessage("note.content.characters");
    }

    @Test
    void textIsHidden() {
        NoteContent content = new NoteContent("Buy milk");

        assertThat(content.toString()).doesNotContain("milk");
    }
}
