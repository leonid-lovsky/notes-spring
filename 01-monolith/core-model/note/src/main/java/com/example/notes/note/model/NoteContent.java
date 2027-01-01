package com.example.notes.note.model;

import com.example.notes.validation.Rule;
import com.example.notes.validation.Rules;
import com.example.notes.common.model.ValueObject;

import java.util.Objects;

public record NoteContent(String value) implements ValueObject {

    public static final Rules<String> RULES = Rules.of(
        NoteContent.class,
        Rule.onlyText("note.content.characters")
    );

    public NoteContent {
        Objects.requireNonNull(value, NoteConstants.VALUE_NULL_MESSAGE);
        RULES.require(value);
    }

    public boolean isBlank() {
        return this.value.isBlank();
    }

    @Override
    public String toString() {
        return NoteConstants.HIDDEN_CONTENT;
    }
}
