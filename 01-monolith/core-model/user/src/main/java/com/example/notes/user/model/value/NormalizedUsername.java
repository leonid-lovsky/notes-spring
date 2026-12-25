package com.example.notes.user.model.value;

import java.util.Locale;

// the form in which usernames are compared, so that Bob and bob are one name; any typed text has it, also one that is no valid username
public record NormalizedUsername(String value) {

    public NormalizedUsername {
        value = value.toLowerCase(Locale.ROOT);
    }
}
