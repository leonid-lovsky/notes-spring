package com.example.notes.model;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import jakarta.validation.constraints.Pattern;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Username
@Pattern(regexp = "[^A-Z]*", message = "{normalized-username.lowercase}")
@Constraint(validatedBy = {})
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface NormalizedUsername {

    String message() default "Invalid normalized username";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
