package com.example.notes.web.thymeleaf.note;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.Errors;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NoteFormValidatorTests {

    private NoteFormValidator validator;
    private NoteForm form;
    private Errors errors;

    @BeforeEach
    void setUp() {
        this.validator = new NoteFormValidator();
        this.form = new NoteForm();
        this.errors = new BeanPropertyBindingResult(this.form, "noteForm");
    }

    @Test
    void supportsNoteForm() {
        assertTrue(this.validator.supports(NoteForm.class));
    }

    @Test
    void doesNotSupportAnotherClass() {
        assertFalse(this.validator.supports(String.class));
    }

    @Test
    void validate() {
        this.form.setContent("Buy milk");

        this.validator.validate(this.form, this.errors);

        assertFalse(this.errors.hasErrors());
    }

    @Test
    void validateWithoutContent() {
        this.validator.validate(this.form, this.errors);

        assertFalse(this.errors.hasErrors());
    }

    @Test
    void validateWithInvalidContent() {
        this.form.setContent("Buy milk\u0000");

        this.validator.validate(this.form, this.errors);

        assertTrue(this.errors.hasFieldErrors("content"));
    }
}
