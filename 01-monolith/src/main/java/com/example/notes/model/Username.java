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

@NotBlank(message = "Enter a username")
@Size(max = Username.MAX_LENGTH, message = "Username must be at most {max} characters")
@Pattern(regexp = "[a-zA-Z0-9-]*", message = "Username can contain only Latin letters, digits and hyphens")
@Pattern(regexp = "[a-zA-Z].*", message = "Username must start with a Latin letter")
@Pattern(regexp = "(?!.*--).*", message = "Username must not contain two hyphens in a row")
@Pattern(regexp = "(?!.*-$).*", message = "Username must not end with a hyphen")
@Constraint(validatedBy = {})
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface Username {

    int MAX_LENGTH = 32;

    String message() default "Invalid username";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
