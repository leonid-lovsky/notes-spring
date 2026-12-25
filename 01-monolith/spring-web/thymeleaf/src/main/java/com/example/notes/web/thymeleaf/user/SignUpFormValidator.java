package com.example.notes.web.thymeleaf.user;

import com.example.notes.user.model.values.Password;
import com.example.notes.user.model.values.Username;
import com.example.notes.web.thymeleaf.form.FieldRules;
import org.springframework.validation.Errors;
import org.springframework.validation.Validator;

public class SignUpFormValidator implements Validator {

    private final FieldRules usernameRules = new FieldRules(UserWebConstants.USERNAME_FIELD, Username.RULES);
    private final FieldRules passwordRules = new FieldRules(UserWebConstants.PASSWORD_FIELD, Password.RULES);

    @Override
    public boolean supports(Class<?> type) {
        return SignUpForm.class.isAssignableFrom(type);
    }

    @Override
    public void validate(Object form, Errors errors) {
        this.usernameRules.check(errors);
        this.passwordRules.check(errors);
    }
}
