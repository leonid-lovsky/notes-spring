package com.example.notes.common.model.values;

import com.example.notes.validation.Rules;
import org.jspecify.annotations.Nullable;

import java.util.Objects;

public abstract class ValueObject<T> {

    private static final String VALUE_NULL_MESSAGE = "value must not be null";
    private static final String VALUE_AS_TEXT = "%s[value=%s]";

    private final T value;

    protected ValueObject(T value, Rules<T> rules) {
        this.value = Objects.requireNonNull(value, VALUE_NULL_MESSAGE);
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
        return VALUE_AS_TEXT.formatted(typeName, this.value);
    }
}
