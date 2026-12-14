package com.example.notes.controller;

import com.example.notes.model.UsernameTakenException;
import com.example.notes.page.Page;
import com.example.notes.page.SignUpForm;
import com.example.notes.page.SignUpPage;
import com.example.notes.service.UserService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.Objects;

@Controller
public class SignUpController {

    private final UserService userService;

    public SignUpController(UserService userService) {
        this.userService = userService;
    }

    @ModelAttribute(WebConstants.PAGE_ATTRIBUTE)
    public Page page() {
        return new SignUpPage();
    }

    @GetMapping(WebConstants.SIGN_UP_URL)
    public String signUpPage(Model model) {
        SignUpForm signUpForm = new SignUpForm();
        model.addAttribute(WebConstants.SIGN_UP_FORM_ATTRIBUTE, signUpForm);
        return WebConstants.SIGN_UP_VIEW;
    }

    @PostMapping(WebConstants.SIGN_UP_URL)
    public String signUp(@Valid @ModelAttribute(WebConstants.SIGN_UP_FORM_ATTRIBUTE) SignUpForm signUpForm, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return WebConstants.SIGN_UP_VIEW;
        }
        String username = Objects.requireNonNull(signUpForm.getUsername());
        String password = Objects.requireNonNull(signUpForm.getPassword());
        try {
            this.userService.create(username, password);
            return WebConstants.REGISTERED_REDIRECT;
        } catch (UsernameTakenException exception) {
            Object[] messageArguments = {username};
            bindingResult.rejectValue(WebConstants.USERNAME_FIELD, WebConstants.USERNAME_TAKEN_CODE, messageArguments, exception.getMessage());
            return WebConstants.SIGN_UP_VIEW;
        }
    }
}
