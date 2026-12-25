package com.example.notes.user.model.value;

import java.util.Locale;

public record NormalizedUsername(String value) {

    public NormalizedUsername {
        value = value.toLowerCase(Locale.ROOT);
    }
}
