package com.example.notes.user;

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
@Size(min = UserConstants.PASSWORD_MIN_LENGTH, message = "{password.too-short}")
@Size(max = UserConstants.PASSWORD_MAX_LENGTH, message = "{password.too-long}")
@Pattern(regexp = UserConstants.PASSWORD_CHARACTERS_PATTERN, message = "{password.characters}")
@Constraint(validatedBy = {})
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidPassword {

    String message() default UserConstants.PASSWORD_INVALID_MESSAGE;

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
