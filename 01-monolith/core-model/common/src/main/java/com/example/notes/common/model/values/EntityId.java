package com.example.notes.common.model.values;

import com.example.notes.validation.Rules;

import java.util.UUID;

public abstract class EntityId extends ValueObject<UUID> {

    protected EntityId(UUID value, Rules<UUID> rules) {
        super(value, rules);
    }

    @Override
    public final String toString() {
        return this.value().toString();
    }
}
