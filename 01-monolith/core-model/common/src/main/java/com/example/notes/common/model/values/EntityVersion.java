package com.example.notes.common.model.values;

import com.example.notes.validation.Rules;

public final class EntityVersion extends ValueObject<Long> {

    public static final Rules<Long> RULES = Rules.of(EntityVersion.class);
    public static final EntityVersion INITIAL = new EntityVersion(0L);

    public EntityVersion(Long value) {
        super(value, RULES);
    }

    @Override
    public String toString() {
        return this.value().toString();
    }
}
