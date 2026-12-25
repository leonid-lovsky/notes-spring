package com.example.notes.note.model.value;

import com.example.notes.shared.model.constant.SharedConstants;
import com.example.notes.shared.model.value.ValueObject;

import java.util.Objects;
import java.util.UUID;

public record NoteId(UUID value) implements ValueObject<UUID> {

    public NoteId {
        Objects.requireNonNull(value, SharedConstants.ID_NULL_MESSAGE);
    }
}
