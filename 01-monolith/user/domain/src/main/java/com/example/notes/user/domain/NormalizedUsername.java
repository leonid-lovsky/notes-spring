package com.example.notes.user.domain;

import com.example.notes.core.domain.ValueObject;

import java.util.Locale;
import java.util.Objects;

public record NormalizedUsername(String value) implements ValueObject {

    public NormalizedUsername {
        Objects.requireNonNull(value, UserConstants.VALUE_NULL_MESSAGE);
        value = value.toLowerCase(Locale.ROOT);
    }

    @Override
    public String toString() {
        return UserConstants.HIDDEN_NORMALIZED_USERNAME;
    }
}
