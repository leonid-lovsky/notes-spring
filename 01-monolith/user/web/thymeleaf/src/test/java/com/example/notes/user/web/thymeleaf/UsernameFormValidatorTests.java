package com.example.notes.user.web.thymeleaf;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.Errors;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UsernameFormValidatorTests {

    private UsernameFormValidator validator;
    private UsernameForm form;
    private Errors errors;

    @BeforeEach
    void setUp() {
        this.validator = new UsernameFormValidator();
        this.form = new UsernameForm();
        this.errors = new BeanPropertyBindingResult(this.form, "usernameForm");
    }

    @Test
    void supportsUsernameForm() {
        assertTrue(this.validator.supports(UsernameForm.class));
    }

    @Test
    void doesNotSupportAnotherClass() {
        assertFalse(this.validator.supports(String.class));
    }

    @Test
    void validate() {
        this.form.setUsername("Bob");

        this.validator.validate(this.form, this.errors);

        assertFalse(this.errors.hasErrors());
    }

    @Test
    void validateWithInvalidUsername() {
        this.form.setUsername("-Bob");

        this.validator.validate(this.form, this.errors);

        assertTrue(this.errors.hasFieldErrors("username"));
    }

    @Test
    void validateEmptyForm() {
        this.validator.validate(this.form, this.errors);

        assertTrue(this.errors.hasFieldErrors("username"));
    }
}
