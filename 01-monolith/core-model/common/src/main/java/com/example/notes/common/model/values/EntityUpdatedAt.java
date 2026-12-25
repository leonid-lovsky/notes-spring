package com.example.notes.common.model.values;

import com.example.notes.common.model.constants.CommonConstants;

import java.time.Instant;
import java.util.Objects;

public record EntityUpdatedAt(Instant value) implements ValueObject<Instant> {

    public EntityUpdatedAt {
        Objects.requireNonNull(value, CommonConstants.UPDATED_AT_NULL_MESSAGE);
    }
}
