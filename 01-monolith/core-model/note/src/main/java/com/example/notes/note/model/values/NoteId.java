package com.example.notes.note.model.values;

import com.example.notes.common.model.constants.CommonConstants;
import com.example.notes.common.model.values.ValueObject;

import java.util.Objects;
import java.util.UUID;

public record NoteId(UUID value) implements ValueObject<UUID> {

    public NoteId {
        Objects.requireNonNull(value, CommonConstants.ID_NULL_MESSAGE);
    }
}
