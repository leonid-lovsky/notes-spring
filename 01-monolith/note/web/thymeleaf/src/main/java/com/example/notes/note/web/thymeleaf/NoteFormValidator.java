package com.example.notes.note.web.thymeleaf;

import com.example.notes.note.domain.NoteContent;
import com.example.notes.core.web.thymeleaf.form.FieldValidator;
import org.springframework.validation.Errors;
import org.springframework.validation.Validator;

public class NoteFormValidator implements Validator {

    private final FieldValidator contentValidator = new FieldValidator("content", NoteContent::new);

    @Override
    public boolean supports(Class<?> type) {
        return NoteForm.class.isAssignableFrom(type);
    }

    @Override
    public void validate(Object form, Errors errors) {
        this.contentValidator.validate(errors);
    }
}
