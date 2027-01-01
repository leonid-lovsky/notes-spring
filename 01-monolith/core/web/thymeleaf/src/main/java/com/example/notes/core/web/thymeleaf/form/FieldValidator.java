package com.example.notes.core.web.thymeleaf.form;

import com.example.notes.core.exception.ValidationException;
import org.springframework.validation.Errors;

import java.util.Objects;
import java.util.function.Consumer;

public record FieldValidator(String field, Consumer<String> valueConstructor) {

    public void validate(Errors errors) {
        Object typedValue = errors.getFieldValue(this.field);
        String typedText = Objects.toString(typedValue, "");
        try {
            this.valueConstructor.accept(typedText);
        } catch (ValidationException exception) {
            String messageKey = Objects.requireNonNull(exception.getMessage());
            errors.rejectValue(this.field, messageKey, messageKey);
        }
    }
}
