package com.example.notes.user.domain;

import com.example.notes.core.domain.ValidationException;
import com.example.notes.core.domain.ValueObject;

import java.util.Objects;

public record Username(String value) implements ValueObject {

    public Username {
        Objects.requireNonNull(value, UserConstants.VALUE_NULL_MESSAGE);
        if (value.isBlank()) {
            throw new ValidationException("username.required");
        }
        if (value.codePoints().count() > UserConstants.USERNAME_MAX_CHARACTERS) {
            throw new ValidationException("username.too-long", UserConstants.USERNAME_MAX_CHARACTERS);
        }
        if (!value.matches(UserConstants.USERNAME_CHARACTERS)) {
            throw new ValidationException("username.characters");
        }
        if (!value.matches(UserConstants.USERNAME_FIRST_LETTER)) {
            throw new ValidationException("username.first-letter");
        }
        if (value.contains(UserConstants.DOUBLE_HYPHEN)) {
            throw new ValidationException("username.double-hyphen");
        }
        if (value.endsWith(UserConstants.HYPHEN)) {
            throw new ValidationException("username.last-hyphen");
        }
    }

    public NormalizedUsername normalized() {
        return new NormalizedUsername(this.value);
    }

    @Override
    public String toString() {
        return UserConstants.HIDDEN_USERNAME;
    }
}
