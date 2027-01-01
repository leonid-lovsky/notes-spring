package com.example.notes.user.domain;

import com.example.notes.core.domain.ValueObject;

import java.util.Locale;
import java.util.Objects;

public record NormalizedUsername(String value) implements ValueObject {

    public NormalizedUsername {
        Objects.requireNonNull(value, "value");
        value = value.toLowerCase(Locale.ROOT);
    }

    @Override
    public String toString() {
        return "NormalizedUsername[hidden]";
    }
}
