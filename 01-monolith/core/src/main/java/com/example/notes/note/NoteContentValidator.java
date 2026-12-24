package com.example.notes.note;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.hibernate.validator.constraintvalidation.HibernateConstraintValidatorContext;
import org.jspecify.annotations.Nullable;

import java.util.EnumSet;
import java.util.Set;

public class NoteContentValidator implements ConstraintValidator<ValidNoteContent, String> {

    @Override
    public boolean isValid(@Nullable String value, ConstraintValidatorContext context) {
        Set<NoteContentRule> brokenRules = value == null ? EnumSet.noneOf(NoteContentRule.class) : NoteContent.brokenRules(value);
        context.disableDefaultConstraintViolation();
        context.unwrap(HibernateConstraintValidatorContext.class)
            .addMessageParameter(NoteConstants.MAX_LENGTH_PARAMETER, NoteConstants.CONTENT_MAX_LENGTH);
        for (NoteContentRule rule : brokenRules) {
            String message = message(rule);
            context.buildConstraintViolationWithTemplate(message).addConstraintViolation();
        }
        return brokenRules.isEmpty();
    }

    private static String message(NoteContentRule rule) {
        return switch (rule) {
            case MAX_LENGTH -> "{note.content.too-long}";
            case CHARACTERS -> "{note.content.characters}";
        };
    }
}
