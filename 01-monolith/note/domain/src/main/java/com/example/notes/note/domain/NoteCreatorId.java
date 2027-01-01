package com.example.notes.note.domain;

import com.example.notes.core.domain.Identifier;

import java.util.Objects;
import java.util.UUID;

public record NoteCreatorId(UUID value) implements Identifier {

    public NoteCreatorId {
        Objects.requireNonNull(value, NoteConstants.VALUE_NULL_MESSAGE);
    }

    public static NoteCreatorId parse(String text) {
        UUID value = UUID.fromString(text);
        return new NoteCreatorId(value);
    }
}
