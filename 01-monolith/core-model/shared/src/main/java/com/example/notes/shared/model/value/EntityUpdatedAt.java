package com.example.notes.shared.model.value;

import com.example.notes.shared.model.constant.SharedConstants;

import java.time.Instant;
import java.util.Objects;

public record EntityUpdatedAt(Instant value) implements ValueObject<Instant> {

    public EntityUpdatedAt {
        Objects.requireNonNull(value, SharedConstants.UPDATED_AT_NULL_MESSAGE);
    }
}
