package com.example.notes.note.model.value;

import java.util.Objects;
import java.util.UUID;

public record NoteId(UUID value) {

    public NoteId {
        Objects.requireNonNull(value, NoteConstants.ID_NULL_MESSAGE);
    }
}
