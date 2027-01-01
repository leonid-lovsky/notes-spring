package com.example.notes.user.domain;

import org.jmolecules.ddd.types.ValueObject;

import java.time.Instant;
import java.util.Objects;

public record UserCreatedAt(Instant value) implements ValueObject {

    public UserCreatedAt {
        Objects.requireNonNull(value, "value");
    }
}
