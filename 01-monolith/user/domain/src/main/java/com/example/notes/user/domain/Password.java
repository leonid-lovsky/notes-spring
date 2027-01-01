package com.example.notes.user.domain;

import com.example.notes.core.exception.ValidationException;
import com.example.notes.core.domain.ValueObject;

import java.util.Objects;

public record Password(String value) implements ValueObject {

    private static final int MIN_CHARACTERS = 8;
    private static final int MAX_CHARACTERS = 64;
    private static final String CHARACTERS = "[A-Za-z0-9\\p{Punct} ]+";

    public Password {
        Objects.requireNonNull(value, "value");
        if (value.isBlank()) {
            throw new ValidationException("password.required");
        }
        if (value.codePoints().count() < MIN_CHARACTERS) {
            throw new ValidationException("password.too-short");
        }
        if (value.codePoints().count() > MAX_CHARACTERS) {
            throw new ValidationException("password.too-long");
        }
        if (!value.matches(CHARACTERS)) {
            throw new ValidationException("password.characters");
        }
    }

    @Override
    public String toString() {
        return "Password[hidden]";
    }
}
