package com.example.notes.user.web.thymeleaf;

import com.example.notes.core.web.thymeleaf.form.FieldValidator;
import com.example.notes.user.domain.Username;
import org.springframework.validation.Errors;
import org.springframework.validation.Validator;

public class UsernameFormValidator implements Validator {

    private final FieldValidator usernameValidator = new FieldValidator("username", Username::new);

    @Override
    public boolean supports(Class<?> type) {
        return UsernameForm.class.isAssignableFrom(type);
    }

    @Override
    public void validate(Object form, Errors errors) {
        this.usernameValidator.validate(errors);
    }
}
