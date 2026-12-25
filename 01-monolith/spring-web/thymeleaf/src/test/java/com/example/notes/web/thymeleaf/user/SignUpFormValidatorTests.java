package com.example.notes.web.thymeleaf.user;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.Errors;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SignUpFormValidatorTests {

    private SignUpFormValidator validator;
    private SignUpForm form;
    private Errors errors;

    @BeforeEach
    void setUp() {
        this.validator = new SignUpFormValidator();
        this.form = new SignUpForm();
        this.errors = new BeanPropertyBindingResult(this.form, "signUpForm");
    }

    @Test
    void supportsSignUpForm() {
        assertTrue(this.validator.supports(SignUpForm.class));
    }

    @Test
    void doesNotSupportAnotherClass() {
        assertFalse(this.validator.supports(String.class));
    }

    @Test
    void validate() {
        this.form.setUsername("Bob");
        this.form.setPassword("correct horse");

        this.validator.validate(this.form, this.errors);

        assertFalse(this.errors.hasErrors());
    }

    @Test
    void validateWithInvalidUsername() {
        this.form.setUsername("-Bob");
        this.form.setPassword("correct horse");

        this.validator.validate(this.form, this.errors);

        assertTrue(this.errors.hasFieldErrors("username"));
    }

    @Test
    void validateWithInvalidPassword() {
        this.form.setUsername("Bob");
        this.form.setPassword("horse");

        this.validator.validate(this.form, this.errors);

        assertTrue(this.errors.hasFieldErrors("password"));
    }

    @Test
    void validateWithoutPassword() {
        this.form.setUsername("Bob");

        this.validator.validate(this.form, this.errors);

        assertTrue(this.errors.hasFieldErrors("password"));
    }
}
