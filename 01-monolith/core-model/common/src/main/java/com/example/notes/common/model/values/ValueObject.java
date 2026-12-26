package com.example.notes.common.model.values;

import com.example.notes.common.model.constants.CommonConstants;
import com.example.notes.validation.Rules;
import org.jspecify.annotations.Nullable;

import java.util.Objects;

public abstract class ValueObject<T> {

    private final T value;

    protected ValueObject(T value, Rules<T> rules) {
        this.value = Objects.requireNonNull(value, CommonConstants.VALUE_NULL_MESSAGE);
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
        return CommonConstants.VALUE_AS_TEXT.formatted(typeName, this.value);
    }
}
