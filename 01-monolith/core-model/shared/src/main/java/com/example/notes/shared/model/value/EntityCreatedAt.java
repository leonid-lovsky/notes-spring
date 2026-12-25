package com.example.notes.shared.model.value;

import com.example.notes.shared.model.constant.SharedConstants;

import java.time.Instant;
import java.util.Objects;

public record EntityCreatedAt(Instant value) implements ValueObject<Instant> {

    public EntityCreatedAt {
        Objects.requireNonNull(value, SharedConstants.CREATED_AT_NULL_MESSAGE);
    }
}
