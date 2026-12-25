package com.example.notes.note.model.value;

import com.example.notes.note.model.constant.NoteConstants;
import java.util.Objects;
import java.util.UUID;

public record CreatorId(UUID value) {

    public CreatorId {
        Objects.requireNonNull(value, NoteConstants.ID_NULL_MESSAGE);
    }

    public static CreatorId parse(String text) {
        UUID value = UUID.fromString(text);
        return new CreatorId(value);
    }
}
