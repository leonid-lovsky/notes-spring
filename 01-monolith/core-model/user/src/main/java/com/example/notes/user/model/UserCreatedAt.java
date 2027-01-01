package com.example.notes.user.model;

import com.example.notes.common.model.ValueObject;

import java.time.Instant;
import java.util.Objects;

public record UserCreatedAt(Instant value) implements ValueObject {

    public UserCreatedAt {
        Objects.requireNonNull(value, UserConstants.VALUE_NULL_MESSAGE);
    }
}
