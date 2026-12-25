package com.example.notes.user.model.values;

import com.example.notes.common.model.values.ValueObject;

import java.util.Locale;

public record NormalizedUsername(String value) implements ValueObject<String> {

    public NormalizedUsername {
        value = value.toLowerCase(Locale.ROOT);
    }
}
