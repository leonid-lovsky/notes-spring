package com.example.notes.user;

import com.example.notes.value.ValueValidator;

import java.util.Locale;

public record Username(@ValidUsername String value) {

    public Username {
        ValueValidator.validate(Username.class, value);
    }

    public static String normalize(String username) {
        return username.toLowerCase(Locale.ROOT);
    }

    public String normalized() {
        return normalize(this.value);
    }
}
