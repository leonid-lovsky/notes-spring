package com.example.notes.user.domain;

import org.jmolecules.ddd.types.ValueObject;

import java.time.Instant;
import java.util.Objects;

public record UserUpdatedAt(Instant value) implements ValueObject {

    public UserUpdatedAt {
        Objects.requireNonNull(value, "value");
    }

    public UserUpdatedAt(UserCreatedAt createdAt) {
        this(createdAt.value());
    }

    public boolean isBefore(UserCreatedAt createdAt) {
        return this.value.isBefore(createdAt.value());
    }

    public UserUpdatedAt laterOf(UserUpdatedAt previous) {
        boolean earlier = this.value.isBefore(previous.value);
        return earlier ? previous : this;
    }
}
