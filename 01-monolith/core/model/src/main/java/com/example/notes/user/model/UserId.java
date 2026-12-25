package com.example.notes.user.model;

import com.example.notes.record.RecordConstants;

import java.util.Objects;
import java.util.UUID;

public record UserId(UUID value) {

    public UserId {
        Objects.requireNonNull(value, RecordConstants.ID_NULL_MESSAGE);
    }

    public static UserId random() {
        UUID value = UUID.randomUUID();
        return new UserId(value);
    }

    public static UserId parse(String text) {
        UUID value = UUID.fromString(text);
        return new UserId(value);
    }

    public String asText() {
        return this.value.toString();
    }
}
