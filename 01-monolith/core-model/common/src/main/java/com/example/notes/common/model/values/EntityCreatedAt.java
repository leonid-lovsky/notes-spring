package com.example.notes.common.model.values;

import com.example.notes.common.model.constants.CommonConstants;

import java.time.Instant;
import java.util.Objects;

public record EntityCreatedAt(Instant value) implements ValueObject<Instant> {

    public EntityCreatedAt {
        Objects.requireNonNull(value, CommonConstants.CREATED_AT_NULL_MESSAGE);
    }
}
