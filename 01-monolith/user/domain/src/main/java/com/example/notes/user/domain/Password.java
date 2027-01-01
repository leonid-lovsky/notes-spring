package com.example.notes.user.domain;

import com.example.notes.core.domain.ValidationException;
import com.example.notes.core.domain.ValueObject;

import java.util.Objects;

public record Password(String value) implements ValueObject {

    public Password {
        Objects.requireNonNull(value, UserConstants.VALUE_NULL_MESSAGE);
        if (value.isBlank()) {
            throw new ValidationException("password.required");
        }
        if (value.codePoints().count() < UserConstants.PASSWORD_MIN_CHARACTERS) {
            throw new ValidationException("password.too-short", UserConstants.PASSWORD_MIN_CHARACTERS);
        }
        if (value.codePoints().count() > UserConstants.PASSWORD_MAX_CHARACTERS) {
            throw new ValidationException("password.too-long", UserConstants.PASSWORD_MAX_CHARACTERS);
        }
        if (!value.matches(UserConstants.PASSWORD_CHARACTERS)) {
            throw new ValidationException("password.characters");
        }
    }

    @Override
    public String toString() {
        return UserConstants.HIDDEN_PASSWORD;
    }
}
