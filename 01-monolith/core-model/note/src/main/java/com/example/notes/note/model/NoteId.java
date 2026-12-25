package com.example.notes.note.model;

import java.util.Objects;
import java.util.UUID;

public record NoteId(UUID value) {

    public NoteId {
        Objects.requireNonNull(value, NoteConstants.ID_NULL_MESSAGE);
    }

    public static NoteId random() {
        UUID value = UUID.randomUUID();
        return new NoteId(value);
    }
}
