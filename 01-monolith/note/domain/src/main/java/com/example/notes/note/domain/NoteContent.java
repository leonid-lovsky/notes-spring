package com.example.notes.note.domain;

import com.example.notes.core.exception.ValidationException;
import com.example.notes.core.domain.ValueObject;

import java.util.Objects;

public record NoteContent(String value) implements ValueObject {

    public NoteContent {
        Objects.requireNonNull(value, NoteConstants.VALUE_NULL_MESSAGE);
        if (!value.matches(NoteConstants.TEXT_CHARACTERS)) {
            throw new ValidationException("note.content.characters");
        }
    }

    public boolean isBlank() {
        return this.value.isBlank();
    }

    @Override
    public String toString() {
        return NoteConstants.HIDDEN_CONTENT;
    }
}
