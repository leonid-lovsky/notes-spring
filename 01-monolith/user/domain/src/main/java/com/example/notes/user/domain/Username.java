package com.example.notes.user.domain;

import com.example.notes.core.exception.ValidationException;
import com.example.notes.core.domain.ValueObject;

import java.util.Objects;

public record Username(String value) implements ValueObject {

    public static final int MAX_CHARACTERS = 32;
    private static final String CHARACTERS = "[A-Za-z0-9-]+";
    private static final String FIRST_LETTER = "[A-Za-z].*";
    private static final String HYPHEN = "-";
    private static final String DOUBLE_HYPHEN = "--";

    public Username {
        Objects.requireNonNull(value, "value");
        if (value.isBlank()) {
            throw new ValidationException("username.required");
        }
        if (value.codePoints().count() > MAX_CHARACTERS) {
            throw new ValidationException("username.too-long");
        }
        if (!value.matches(CHARACTERS)) {
            throw new ValidationException("username.characters");
        }
        if (!value.matches(FIRST_LETTER)) {
            throw new ValidationException("username.first-letter");
        }
        if (value.contains(DOUBLE_HYPHEN)) {
            throw new ValidationException("username.double-hyphen");
        }
        if (value.endsWith(HYPHEN)) {
            throw new ValidationException("username.last-hyphen");
        }
    }

    public NormalizedUsername normalized() {
        return new NormalizedUsername(this.value);
    }

    @Override
    public String toString() {
        return "Username[hidden]";
    }
}
