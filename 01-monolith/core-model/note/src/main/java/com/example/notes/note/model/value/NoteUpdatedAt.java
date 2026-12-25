package com.example.notes.note.model.value;

import com.example.notes.note.model.NoteConstants;
import java.time.Instant;
import java.util.Objects;

public record NoteUpdatedAt(Instant value) {

    public NoteUpdatedAt {
        Objects.requireNonNull(value, NoteConstants.UPDATED_AT_NULL_MESSAGE);
    }
}
