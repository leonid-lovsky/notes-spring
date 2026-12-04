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

@Controller
public class SignUpController {

    private static final String SIGN_UP_PATH = "/signup";
    private static final String SIGN_UP_VIEW = "signup";

    private final UserService userService;

    public SignUpController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping(SIGN_UP_PATH)
    public String signUpPage(Model model) {
        SignUpForm signUpForm = new SignUpForm();
        model.addAttribute("signUpForm", signUpForm);
        return SIGN_UP_VIEW;
    }

    @PostMapping(SIGN_UP_PATH)
    public String signUp(@Valid @ModelAttribute SignUpForm signUpForm, BindingResult bindingResult, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return SIGN_UP_VIEW;
        }
        try {
            User user = this.userService.create(signUpForm.getUsername());
            String message = "Signed up as " + user.getUsername();
            redirectAttributes.addFlashAttribute("message", message);
            return "redirect:" + SIGN_UP_PATH;
        } catch (UsernameTakenException exception) {
            bindingResult.rejectValue("username", "taken", exception.getMessage());
            return SIGN_UP_VIEW;
        }
    }
}
