package com.example.notes.user.domain;

import com.example.notes.core.domain.ValueObject;

import java.time.Instant;
import java.util.Objects;

public record UserUpdatedAt(Instant value) implements ValueObject {

    public UserUpdatedAt {
        Objects.requireNonNull(value, UserConstants.VALUE_NULL_MESSAGE);
    }

    public UserUpdatedAt(UserCreatedAt createdAt) {
        this(createdAt.value());
    }

    public boolean isBefore(UserCreatedAt createdAt) {
        return this.value.isBefore(createdAt.value());
    }
}
