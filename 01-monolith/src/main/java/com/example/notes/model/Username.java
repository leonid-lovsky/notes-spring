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
@Size(max = Username.MAX_LENGTH, message = "{username.too-long}")
@Pattern(regexp = "[a-zA-Z0-9-]*", message = "{username.characters}")
@Pattern(regexp = "[a-zA-Z].*", message = "{username.first-letter}")
@Pattern(regexp = "(?!.*--).*", message = "{username.double-hyphen}")
@Pattern(regexp = "(?!.*-$).*", message = "{username.last-hyphen}")
@Constraint(validatedBy = {})
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.ANNOTATION_TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface Username {

    int MAX_LENGTH = 32;

    String message() default "Invalid username";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
