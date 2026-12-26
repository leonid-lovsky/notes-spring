package com.example.notes.common.model.values;

import com.example.notes.validation.Rules;

import java.util.UUID;

public abstract class EntityId extends ValueObject<UUID> {

    public static final Rules<UUID> RULES = Rules.of(EntityId.class);

    protected EntityId(UUID value) {
        super(value, RULES);
    }

    @Override
    public final String toString() {
        return this.value().toString();
    }
}
