package com.example.notes.user.model;

import com.example.notes.common.model.ValueObject;

import java.util.Objects;

public record PasswordHash(String value) implements ValueObject {

    public PasswordHash {
        Objects.requireNonNull(value, UserConstants.VALUE_NULL_MESSAGE);
    }

    @Override
    public String toString() {
        return UserConstants.HIDDEN_PASSWORD_HASH;
    }
}
