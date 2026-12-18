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

@NotBlank(message = "{username.required}")
@Size(max = ModelConstants.USERNAME_MAX_LENGTH, message = "{username.too-long}")
@Pattern(regexp = ModelConstants.USERNAME_CHARACTERS_PATTERN, message = "{username.characters}")
@Pattern(regexp = ModelConstants.USERNAME_FIRST_LETTER_PATTERN, message = "{username.first-letter}")
@Pattern(regexp = ModelConstants.USERNAME_DOUBLE_HYPHEN_PATTERN, message = "{username.double-hyphen}")
@Pattern(regexp = ModelConstants.USERNAME_LAST_HYPHEN_PATTERN, message = "{username.last-hyphen}")
@Constraint(validatedBy = {})
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.ANNOTATION_TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface Username {

    String message() default ModelConstants.USERNAME_INVALID_MESSAGE;

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
