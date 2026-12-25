package com.example.notes.web.thymeleaf.user;

import com.example.notes.user.model.values.Password;
import com.example.notes.user.model.values.Username;
import com.example.notes.user.service.CreateUserService;
import com.example.notes.user.service.UsernameTakenException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.Objects;

@Controller
class SignUpController {

    private final CreateUserService createUserService;

    public SignUpController(CreateUserService createUserService) {
        this.createUserService = createUserService;
    }

    @InitBinder(UserWebConstants.SIGN_UP_FORM_ATTRIBUTE)
    public void initSignUpFormBinder(WebDataBinder dataBinder) {
        SignUpFormValidator validator = new SignUpFormValidator();
        dataBinder.setValidator(validator);
    }

    @GetMapping(UserWebConstants.SIGN_UP_URL)
    public String initCreationForm(Model model) {
        SignUpForm signUpForm = new SignUpForm();
        model.addAttribute(UserWebConstants.SIGN_UP_FORM_ATTRIBUTE, signUpForm);
        return UserWebConstants.SIGN_UP_VIEW;
    }

    @PostMapping(UserWebConstants.SIGN_UP_URL)
    public String processCreationForm(@Validated @ModelAttribute(UserWebConstants.SIGN_UP_FORM_ATTRIBUTE) SignUpForm signUpForm, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return UserWebConstants.SIGN_UP_VIEW;
        }
        String typedUsername = Objects.requireNonNull(signUpForm.getUsername());
        Username username = new Username(typedUsername);
        String typedPassword = Objects.requireNonNull(signUpForm.getPassword());
        Password password = new Password(typedPassword);
        try {
            this.createUserService.create(username, password);
            return UserWebConstants.REGISTERED_REDIRECT;
        } catch (UsernameTakenException exception) {
            Object[] messageArguments = {typedUsername};
            bindingResult.rejectValue(UserWebConstants.USERNAME_FIELD, UserWebConstants.USERNAME_TAKEN_CODE, messageArguments, exception.getMessage());
            return UserWebConstants.SIGN_UP_VIEW;
        }
    }
}
