package com.example.notes.note.model;

import com.example.notes.common.model.ValueObject;

import java.time.Instant;
import java.util.Objects;

public record NoteCreatedAt(Instant value) implements ValueObject {

    public NoteCreatedAt {
        Objects.requireNonNull(value, NoteConstants.VALUE_NULL_MESSAGE);
    }
}
