package com.example.notes.value;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validation;
import jakarta.validation.Validator;

import java.util.Objects;
import java.util.Set;

public final class ValueValidator {

    private static final Validator VALIDATOR = Validation.buildDefaultValidatorFactory().getValidator();

    private ValueValidator() {

    }

    // checks a value by the annotations on the field of its record, before the record exists
    public static <T extends Record> void validate(Class<T> type, String value) {
        Objects.requireNonNull(value, () -> ValueConstants.VALUE_NULL_MESSAGE.formatted(type.getSimpleName()));
        Set<ConstraintViolation<T>> violations = VALIDATOR.validateValue(type, ValueConstants.VALUE_FIELD, value);
        if (!violations.isEmpty()) {
            throw new ConstraintViolationException(violations);
        }
    }
}
