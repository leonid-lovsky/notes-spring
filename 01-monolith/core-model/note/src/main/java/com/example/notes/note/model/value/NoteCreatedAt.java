package com.example.notes.note.model.value;

import com.example.notes.note.model.NoteConstants;
import java.time.Instant;
import java.util.Objects;

public record NoteCreatedAt(Instant value) {

    public NoteCreatedAt {
        Objects.requireNonNull(value, NoteConstants.CREATED_AT_NULL_MESSAGE);
    }
}
