package com.example.notes.web.thymeleaf.form;

import com.example.notes.core.domain.ValidationException;
import com.example.notes.core.domain.ValueObject;
import org.springframework.validation.Errors;

import java.util.Objects;
import java.util.function.Function;

public record FieldValidator(String field, Function<String, ValueObject> valueConstructor) {

    public void validate(Errors errors) {
        Object typedValue = errors.getFieldValue(this.field);
        String typedText = Objects.toString(typedValue, "");
        try {
            this.valueConstructor.apply(typedText);
        } catch (ValidationException exception) {
            String messageKey = exception.getMessage();
            Object[] messageArguments = exception.limits().toArray();
            errors.rejectValue(this.field, messageKey, messageArguments, messageKey);
        }
    }
}
