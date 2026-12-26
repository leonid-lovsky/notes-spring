package com.example.notes.user.model.values;

import com.example.notes.common.model.values.EntityId;

import java.util.UUID;

public final class UserId extends EntityId {

    public UserId(UUID value) {
        super(value);
    }

    public static UserId parse(String text) {
        UUID value = UUID.fromString(text);
        return new UserId(value);
    }

    public String asText() {
        return this.value().toString();
    }
}
