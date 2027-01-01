package com.example.notes.user.web.thymeleaf;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.Errors;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DeleteAccountFormValidatorTests {

    private DeleteAccountFormValidator validator;
    private DeleteAccountForm form;
    private Errors errors;

    @BeforeEach
    void setUp() {
        this.validator = new DeleteAccountFormValidator();
        this.form = new DeleteAccountForm();
        this.errors = new BeanPropertyBindingResult(this.form, "deleteAccountForm");
    }

    @Test
    void supportsDeleteAccountForm() {
        assertTrue(this.validator.supports(DeleteAccountForm.class));
    }

    @Test
    void doesNotSupportAnotherClass() {
        assertFalse(this.validator.supports(String.class));
    }

    @Test
    void validate() {
        this.form.setPassword("correct horse");

        this.validator.validate(this.form, this.errors);

        assertFalse(this.errors.hasErrors());
    }

    @Test
    void validateWithInvalidPassword() {
        this.form.setPassword("horse");

        this.validator.validate(this.form, this.errors);

        assertTrue(this.errors.hasFieldErrors("password"));
    }

    @Test
    void validateEmptyForm() {
        this.validator.validate(this.form, this.errors);

        assertTrue(this.errors.hasFieldErrors("password"));
    }
}
