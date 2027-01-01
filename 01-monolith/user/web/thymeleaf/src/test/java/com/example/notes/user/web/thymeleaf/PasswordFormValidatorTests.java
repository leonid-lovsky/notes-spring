package com.example.notes.user.web.thymeleaf;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.Errors;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PasswordFormValidatorTests {

    private PasswordFormValidator validator;
    private PasswordForm form;
    private Errors errors;

    @BeforeEach
    void setUp() {
        this.validator = new PasswordFormValidator();
        this.form = new PasswordForm();
        this.errors = new BeanPropertyBindingResult(this.form, "passwordForm");
    }

    @Test
    void supportsPasswordForm() {
        assertTrue(this.validator.supports(PasswordForm.class));
    }

    @Test
    void doesNotSupportAnotherClass() {
        assertFalse(this.validator.supports(String.class));
    }

    @Test
    void validate() {
        this.form.setCurrentPassword("correct horse");
        this.form.setNewPassword("wrong horse");

        this.validator.validate(this.form, this.errors);

        assertFalse(this.errors.hasErrors());
    }

    @Test
    void validateWithInvalidCurrentPassword() {
        this.form.setCurrentPassword("horse");
        this.form.setNewPassword("wrong horse");

        this.validator.validate(this.form, this.errors);

        assertTrue(this.errors.hasFieldErrors("currentPassword"));
        assertFalse(this.errors.hasFieldErrors("newPassword"));
    }

    @Test
    void validateWithInvalidNewPassword() {
        this.form.setCurrentPassword("correct horse");
        this.form.setNewPassword("horse");

        this.validator.validate(this.form, this.errors);

        assertTrue(this.errors.hasFieldErrors("newPassword"));
        assertFalse(this.errors.hasFieldErrors("currentPassword"));
    }

    @Test
    void validateEmptyForm() {
        this.validator.validate(this.form, this.errors);

        assertTrue(this.errors.hasFieldErrors("currentPassword"));
        assertTrue(this.errors.hasFieldErrors("newPassword"));
    }
}
