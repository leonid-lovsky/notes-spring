package com.example.notes.user.domain;

import com.example.notes.core.domain.ValueObject;

import java.util.Objects;

public record PasswordHash(String value) implements ValueObject {

    public PasswordHash {
        Objects.requireNonNull(value, "value");
    }

    @Override
    public String toString() {
        return "PasswordHash[hidden]";
    }
}
