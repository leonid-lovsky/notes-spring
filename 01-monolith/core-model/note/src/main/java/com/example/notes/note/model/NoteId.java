package com.example.notes.note.model;

import com.example.notes.common.model.Identifier;

import java.util.Objects;
import java.util.UUID;

public record NoteId(UUID value) implements Identifier {

    public NoteId {
        Objects.requireNonNull(value, NoteConstants.VALUE_NULL_MESSAGE);
    }
}
