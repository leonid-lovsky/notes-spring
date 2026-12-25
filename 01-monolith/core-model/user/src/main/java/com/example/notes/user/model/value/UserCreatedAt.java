package com.example.notes.user.model.value;

import com.example.notes.user.model.constant.UserConstants;
import java.time.Instant;
import java.util.Objects;

public record UserCreatedAt(Instant value) {

    public UserCreatedAt {
        Objects.requireNonNull(value, UserConstants.CREATED_AT_NULL_MESSAGE);
    }
}
