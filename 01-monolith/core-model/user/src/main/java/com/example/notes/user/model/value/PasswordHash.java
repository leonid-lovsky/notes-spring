package com.example.notes.user.model.value;

import com.example.notes.user.model.constants.UserConstants;
import com.example.notes.common.model.value.ValueObject;
import java.util.Objects;

public record PasswordHash(String value) implements ValueObject<String> {

    public PasswordHash {
        Objects.requireNonNull(value, UserConstants.PASSWORD_HASH_NULL_MESSAGE);
    }

    @Override
    public String toString() {
        return UserConstants.HIDDEN_PASSWORD_HASH;
    }
}
