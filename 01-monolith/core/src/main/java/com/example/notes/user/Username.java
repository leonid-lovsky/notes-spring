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

@NotBlank(message = "{username.required}")
@Size(max = UserConstants.USERNAME_MAX_LENGTH, message = "{username.too-long}")
@Pattern(regexp = UserConstants.USERNAME_CHARACTERS_PATTERN, message = "{username.characters}")
@Pattern(regexp = UserConstants.USERNAME_FIRST_LETTER_PATTERN, message = "{username.first-letter}")
@Pattern(regexp = UserConstants.USERNAME_DOUBLE_HYPHEN_PATTERN, message = "{username.double-hyphen}")
@Pattern(regexp = UserConstants.USERNAME_LAST_HYPHEN_PATTERN, message = "{username.last-hyphen}")
@Constraint(validatedBy = {})
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.ANNOTATION_TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface Username {

    String message() default UserConstants.USERNAME_INVALID_MESSAGE;

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
