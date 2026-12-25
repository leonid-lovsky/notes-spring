package com.example.notes.user.model;

import java.time.Instant;
import java.util.Objects;

public record UserUpdatedAt(Instant value) {

    public UserUpdatedAt {
        Objects.requireNonNull(value, UserConstants.UPDATED_AT_NULL_MESSAGE);
    }
}
