package com.example.notes.user;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.hibernate.validator.constraintvalidation.HibernateConstraintValidatorContext;
import org.jspecify.annotations.Nullable;

import java.util.EnumSet;
import java.util.Set;

public class UsernameValidator implements ConstraintValidator<ValidUsername, String> {

    @Override
    public boolean isValid(@Nullable String value, ConstraintValidatorContext context) {
        Set<UsernameRule> brokenRules = value == null ? EnumSet.of(UsernameRule.REQUIRED) : Username.brokenRules(value);
        context.disableDefaultConstraintViolation();
        context.unwrap(HibernateConstraintValidatorContext.class)
            .addMessageParameter(UserConstants.MAX_LENGTH_PARAMETER, UserConstants.USERNAME_MAX_LENGTH);
        for (UsernameRule rule : brokenRules) {
            String message = message(rule);
            context.buildConstraintViolationWithTemplate(message).addConstraintViolation();
        }
        return brokenRules.isEmpty();
    }

    private static String message(UsernameRule rule) {
        return switch (rule) {
            case REQUIRED -> "{username.required}";
            case MAX_LENGTH -> "{username.too-long}";
            case CHARACTERS -> "{username.characters}";
            case FIRST_LETTER -> "{username.first-letter}";
            case DOUBLE_HYPHEN -> "{username.double-hyphen}";
            case LAST_HYPHEN -> "{username.last-hyphen}";
        };
    }
}
