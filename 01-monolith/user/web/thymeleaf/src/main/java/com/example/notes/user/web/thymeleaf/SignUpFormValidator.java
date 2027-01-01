package com.example.notes.user.web.thymeleaf;

import com.example.notes.user.domain.Password;
import com.example.notes.user.domain.Username;
import com.example.notes.core.web.thymeleaf.form.FieldValidator;
import org.springframework.validation.Errors;
import org.springframework.validation.Validator;

public class SignUpFormValidator implements Validator {

    private final FieldValidator usernameValidator = new FieldValidator("username", Username::new);
    private final FieldValidator passwordValidator = new FieldValidator("password", Password::new);

    @Override
    public boolean supports(Class<?> type) {
        return SignUpForm.class.isAssignableFrom(type);
    }

    @Override
    public void validate(Object form, Errors errors) {
        this.usernameValidator.validate(errors);
        this.passwordValidator.validate(errors);
    }
}
