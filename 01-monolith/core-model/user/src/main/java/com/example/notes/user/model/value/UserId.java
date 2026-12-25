package com.example.notes.user.model.value;

import com.example.notes.shared.model.constant.SharedConstants;
import com.example.notes.shared.model.value.ValueObject;

import java.util.Objects;
import java.util.UUID;

public record UserId(UUID value) implements ValueObject<UUID> {

    public UserId {
        Objects.requireNonNull(value, SharedConstants.ID_NULL_MESSAGE);
    }

    public static UserId parse(String text) {
        UUID value = UUID.fromString(text);
        return new UserId(value);
    }

    public String asText() {
        return this.value.toString();
    }
}
