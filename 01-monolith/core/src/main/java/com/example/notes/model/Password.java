package com.example.notes.model;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@NotBlank(message = "{password.required}")
@Size(min = ModelConstants.PASSWORD_MIN_LENGTH, message = "{password.too-short}")
@Size(max = ModelConstants.PASSWORD_MAX_LENGTH, message = "{password.too-long}")
@Pattern(regexp = ModelConstants.PASSWORD_CHARACTERS_PATTERN, message = "{password.characters}")
@Constraint(validatedBy = {})
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface Password {

    String message() default ModelConstants.PASSWORD_INVALID_MESSAGE;

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
