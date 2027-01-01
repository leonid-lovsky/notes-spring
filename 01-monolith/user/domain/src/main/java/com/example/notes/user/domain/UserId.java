package com.example.notes.user.domain;

import com.example.notes.core.domain.Identifier;

import java.util.Objects;
import java.util.UUID;

public record UserId(UUID value) implements Identifier {

    public UserId {
        Objects.requireNonNull(value, "value");
    }

    public static UserId parse(String text) {
        UUID value = UUID.fromString(text);
        return new UserId(value);
    }

    public String asText() {
        return this.value.toString();
    }
}
