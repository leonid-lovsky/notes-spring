package com.example.notes.user.model;

import com.example.notes.common.model.ValueObject;

import java.util.Objects;

public record UserVersion(Long value) implements ValueObject {

    public static final UserVersion INITIAL = new UserVersion(0L);

    public UserVersion {
        Objects.requireNonNull(value, UserConstants.VALUE_NULL_MESSAGE);
    }
}
