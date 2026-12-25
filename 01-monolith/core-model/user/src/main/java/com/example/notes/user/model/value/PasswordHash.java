package com.example.notes.user.model.value;

import java.util.Objects;

public record PasswordHash(String value) {

    public PasswordHash {
        Objects.requireNonNull(value, UserConstants.PASSWORD_HASH_NULL_MESSAGE);
    }

    // the text that a record makes of its fields would put the hash into a log
    @Override
    public String toString() {
        return UserConstants.PASSWORD_HASH_TEXT;
    }
}
