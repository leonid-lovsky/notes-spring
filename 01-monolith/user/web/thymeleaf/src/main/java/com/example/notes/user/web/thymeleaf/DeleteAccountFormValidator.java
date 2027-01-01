package com.example.notes.user.web.thymeleaf;

import com.example.notes.core.web.thymeleaf.form.FieldValidator;
import com.example.notes.user.domain.Password;
import org.springframework.validation.Errors;
import org.springframework.validation.Validator;

public class DeleteAccountFormValidator implements Validator {

    private final FieldValidator passwordValidator = new FieldValidator("password", Password::new);

    @Override
    public boolean supports(Class<?> type) {
        return DeleteAccountForm.class.isAssignableFrom(type);
    }

    @Override
    public void validate(Object form, Errors errors) {
        this.passwordValidator.validate(errors);
    }
}
