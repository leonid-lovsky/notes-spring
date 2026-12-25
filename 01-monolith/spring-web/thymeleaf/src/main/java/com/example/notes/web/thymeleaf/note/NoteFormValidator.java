package com.example.notes.web.thymeleaf.note;

import com.example.notes.note.model.values.NoteContent;
import com.example.notes.web.thymeleaf.form.FieldRules;
import org.springframework.validation.Errors;
import org.springframework.validation.Validator;

public class NoteFormValidator implements Validator {

    private final FieldRules contentRules = new FieldRules(NoteWebConstants.CONTENT_FIELD, NoteContent.RULES);

    @Override
    public boolean supports(Class<?> type) {
        return NoteForm.class.isAssignableFrom(type);
    }

    @Override
    public void validate(Object form, Errors errors) {
        this.contentRules.check(errors);
    }
}
