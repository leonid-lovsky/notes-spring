package com.example.notes.user.model.value;

import com.example.notes.shared.model.value.ValueObject;

import java.util.Locale;

public record NormalizedUsername(String value) implements ValueObject<String> {

    public NormalizedUsername {
        value = value.toLowerCase(Locale.ROOT);
    }
}
