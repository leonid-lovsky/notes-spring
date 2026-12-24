package com.example.notes.note;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Size(max = NoteConstants.CONTENT_MAX_LENGTH, message = "{note.content.too-long}")
@Pattern(regexp = NoteConstants.CONTENT_CHARACTERS_PATTERN, message = "{note.content.characters}")
@Constraint(validatedBy = {})
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidNoteContent {

    String message() default NoteConstants.CONTENT_INVALID_MESSAGE;

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
