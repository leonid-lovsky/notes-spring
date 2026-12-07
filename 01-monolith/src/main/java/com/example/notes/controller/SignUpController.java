package com.example.notes.controller;

import com.example.notes.model.User;
import com.example.notes.model.UsernameTakenException;
import com.example.notes.service.UserService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.view.UrlBasedViewResolver;

@Controller
public class SignUpController {

    public static final String SIGN_UP_PATH = "/signup";
    private static final String SIGN_UP_VIEW = "signup";
    private static final String SIGN_UP_FORM_ATTRIBUTE = "signUpForm";
    private static final String SIGNED_UP_USERNAME_ATTRIBUTE = "signedUpUsername";
    private static final String USERNAME_FIELD = "username";
    private static final String USERNAME_TAKEN_CODE = "signup.username.taken";

    private final UserService userService;

    public SignUpController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping(SIGN_UP_PATH)
    public String signUpPage(Model model) {
        SignUpForm signUpForm = new SignUpForm();
        model.addAttribute(SIGN_UP_FORM_ATTRIBUTE, signUpForm);
        return SIGN_UP_VIEW;
    }

    @PostMapping(SIGN_UP_PATH)
    public String signUp(@Valid @ModelAttribute(SIGN_UP_FORM_ATTRIBUTE) SignUpForm signUpForm, BindingResult bindingResult, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return SIGN_UP_VIEW;
        }
        try {
            User user = this.userService.create(signUpForm.getUsername(), signUpForm.getPassword());
            redirectAttributes.addFlashAttribute(SIGNED_UP_USERNAME_ATTRIBUTE, user.getUsername());
            return UrlBasedViewResolver.REDIRECT_URL_PREFIX + SIGN_UP_PATH;
        } catch (UsernameTakenException exception) {
            Object[] messageArguments = {signUpForm.getUsername()};
            bindingResult.rejectValue(USERNAME_FIELD, USERNAME_TAKEN_CODE, messageArguments, exception.getMessage());
            return SIGN_UP_VIEW;
        }
    }
}
