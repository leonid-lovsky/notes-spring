package com.example.notes.user.model.values;

import com.example.notes.common.model.constants.CommonConstants;
import com.example.notes.common.model.values.ValueObject;

import java.util.Objects;
import java.util.UUID;

public record UserId(UUID value) implements ValueObject<UUID> {

    public UserId {
        Objects.requireNonNull(value, CommonConstants.ID_NULL_MESSAGE);
    }

    public static UserId parse(String text) {
        UUID value = UUID.fromString(text);
        return new UserId(value);
    }

    public String asText() {
        return this.value.toString();
    }
}
