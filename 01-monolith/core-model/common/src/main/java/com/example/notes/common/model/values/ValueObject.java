package com.example.notes.common.model.values;

import com.example.notes.validation.Rules;
import org.jspecify.annotations.Nullable;

import java.util.Objects;

public abstract class ValueObject<T> {

    private static final String VALUE_NULL_MESSAGE = "value must not be null";
    private static final String FOREIGN_RULES_MESSAGE = "%s must not take the rules of %s";
    private static final String HIDDEN_VALUE = "%s[hidden]";

    private final T value;

    protected ValueObject(T value, Rules<T> rules) {
        this.value = Objects.requireNonNull(value, VALUE_NULL_MESSAGE);
        Class<?> owner = rules.owner();
        if (!owner.isInstance(this)) {
            String typeName = this.getClass().getSimpleName();
            throw new IllegalArgumentException(FOREIGN_RULES_MESSAGE.formatted(typeName, owner.getSimpleName()));
        }
        rules.require(value);
    }

    public final T value() {
        return this.value;
    }

    @Override
    public final boolean equals(@Nullable Object other) {
        return other instanceof ValueObject<?> otherValue
            && this.getClass() == otherValue.getClass()
            && this.value.equals(otherValue.value);
    }

    @Override
    public final int hashCode() {
        return this.value.hashCode();
    }

    @Override
    public String toString() {
        String typeName = this.getClass().getSimpleName();
        return HIDDEN_VALUE.formatted(typeName);
    }
}
