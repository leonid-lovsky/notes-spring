package com.example.notes.note.model;

import com.example.notes.record.RecordConstants;

import java.util.Objects;
import java.util.UUID;

// the identifier of the user who created the note, so that a note needs to know nothing else about users
public record CreatorId(UUID value) {

    public CreatorId {
        Objects.requireNonNull(value, RecordConstants.ID_NULL_MESSAGE);
    }

    public static CreatorId parse(String text) {
        UUID value = UUID.fromString(text);
        return new CreatorId(value);
    }
}
