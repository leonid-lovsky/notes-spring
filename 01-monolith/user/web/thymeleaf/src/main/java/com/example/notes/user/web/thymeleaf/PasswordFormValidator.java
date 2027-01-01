package com.example.notes.user.web.thymeleaf;

import com.example.notes.core.web.thymeleaf.form.FieldValidator;
import com.example.notes.user.domain.Password;
import org.springframework.validation.Errors;
import org.springframework.validation.Validator;

public class PasswordFormValidator implements Validator {

    private final FieldValidator currentPasswordValidator = new FieldValidator("currentPassword", Password::new);
    private final FieldValidator newPasswordValidator = new FieldValidator("newPassword", Password::new);

    @Override
    public boolean supports(Class<?> type) {
        return PasswordForm.class.isAssignableFrom(type);
    }

    @Override
    public void validate(Object form, Errors errors) {
        this.currentPasswordValidator.validate(errors);
        this.newPasswordValidator.validate(errors);
    }
}
