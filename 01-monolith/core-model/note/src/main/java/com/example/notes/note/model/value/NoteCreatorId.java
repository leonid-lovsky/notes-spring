package com.example.notes.note.model.value;

import com.example.notes.common.model.constants.CommonConstants;
import com.example.notes.common.model.value.ValueObject;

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
