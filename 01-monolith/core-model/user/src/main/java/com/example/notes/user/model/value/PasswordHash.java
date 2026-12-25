package com.example.notes.user.model.value;

import com.example.notes.user.model.constant.UserConstants;
import java.util.Objects;

public record PasswordHash(String value) {

    public PasswordHash {
        Objects.requireNonNull(value, UserConstants.PASSWORD_HASH_NULL_MESSAGE);
    }

    @Override
    public String toString() {
        return UserConstants.HIDDEN_PASSWORD_HASH;
    }
}
