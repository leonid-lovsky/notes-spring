package com.example.notes.user.domain;

import org.jmolecules.ddd.types.ValueObject;

import java.util.Objects;

public record UserVersion(Long value) implements ValueObject {

    public static final UserVersion INITIAL = new UserVersion(0L);

    public UserVersion {
        Objects.requireNonNull(value, "value");
    }
}
