package com.example.notes.note.model;

import java.time.Instant;
import java.util.Objects;

public record NoteUpdatedAt(Instant value) {

    public NoteUpdatedAt {
        Objects.requireNonNull(value, NoteConstants.UPDATED_AT_NULL_MESSAGE);
    }
}
