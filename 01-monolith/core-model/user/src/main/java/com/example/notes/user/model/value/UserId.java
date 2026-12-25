package com.example.notes.user.model.value;

import com.example.notes.user.model.constant.UserConstants;
import java.util.Objects;
import java.util.UUID;

public record UserId(UUID value) {

    public UserId {
        Objects.requireNonNull(value, UserConstants.ID_NULL_MESSAGE);
    }

    public static UserId parse(String text) {
        UUID value = UUID.fromString(text);
        return new UserId(value);
    }

    public String asText() {
        return this.value.toString();
    }
}
