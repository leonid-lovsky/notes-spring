package com.example.notes.note.model;

import com.example.notes.common.model.Identifier;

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
