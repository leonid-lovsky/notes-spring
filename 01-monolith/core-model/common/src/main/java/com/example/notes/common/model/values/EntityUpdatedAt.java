package com.example.notes.common.model.values;

import com.example.notes.validation.Rules;

import java.time.Instant;

public final class EntityUpdatedAt extends ValueObject<Instant> {

    public static final Rules<Instant> RULES = Rules.of();

    public EntityUpdatedAt(Instant value) {
        super(value, RULES);
    }

    @Override
    public String toString() {
        return this.value().toString();
    }
}
