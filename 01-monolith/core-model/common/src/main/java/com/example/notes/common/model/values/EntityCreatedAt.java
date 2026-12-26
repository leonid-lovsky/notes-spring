package com.example.notes.common.model.values;

import com.example.notes.validation.Rules;

import java.time.Instant;

public final class EntityCreatedAt extends ValueObject<Instant> {

    public static final Rules<Instant> RULES = Rules.of(EntityCreatedAt.class);

    public EntityCreatedAt(Instant value) {
        super(value, RULES);
    }

    @Override
    public String toString() {
        return this.value().toString();
    }
}
