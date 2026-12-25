package com.example.notes.note.model;

import java.time.Instant;
import java.util.Objects;

public record NoteCreatedAt(Instant value) {

    public NoteCreatedAt {
        Objects.requireNonNull(value, NoteConstants.CREATED_AT_NULL_MESSAGE);
    }
}
