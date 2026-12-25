package com.example.notes.note.model.values;

import com.example.notes.common.model.constants.CommonConstants;
import com.example.notes.common.model.values.ValueObject;

import java.util.Objects;
import java.util.UUID;

public record NoteCreatorId(UUID value) implements ValueObject<UUID> {

    public NoteCreatorId {
        Objects.requireNonNull(value, CommonConstants.ID_NULL_MESSAGE);
    }

    public static NoteCreatorId parse(String text) {
        UUID value = UUID.fromString(text);
        return new NoteCreatorId(value);
    }
}
