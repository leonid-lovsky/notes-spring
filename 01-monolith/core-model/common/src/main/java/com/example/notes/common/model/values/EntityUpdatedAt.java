package com.example.notes.common.model.values;

import com.example.notes.validation.Rules;

import java.time.Instant;

public final class EntityUpdatedAt extends ValueObject<Instant> {

    public static final Rules<Instant> RULES = Rules.of(EntityUpdatedAt.class);

    public EntityUpdatedAt(Instant value) {
        super(value, RULES);
    }

    public EntityUpdatedAt(EntityCreatedAt createdAt) {
        this(createdAt.value());
    }

    public boolean isBefore(EntityCreatedAt createdAt) {
        return this.value().isBefore(createdAt.value());
    }

    public EntityUpdatedAt laterOf(EntityUpdatedAt previous) {
        boolean earlier = this.value().isBefore(previous.value());
        return earlier ? previous : this;
    }

    @Override
    public String toString() {
        return this.value().toString();
    }
}
