package com.example.notes.note.domain;

import com.example.notes.core.exception.ValidationException;
import com.example.notes.core.domain.ValueObject;

import java.util.Objects;

public record NoteContent(String value) implements ValueObject {

    private static final String CHARACTERS = "[^\\x00\\p{Cs}]*";

    public NoteContent {
        Objects.requireNonNull(value, "value");
        if (!value.matches(CHARACTERS)) {
            throw new ValidationException("note.content.characters");
        }
    }

    public boolean isBlank() {
        return this.value.isBlank();
    }

    @Override
    public String toString() {
        return "NoteContent[hidden]";
    }
}
