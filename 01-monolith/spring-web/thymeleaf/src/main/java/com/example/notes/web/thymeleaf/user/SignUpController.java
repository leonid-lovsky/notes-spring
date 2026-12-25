package com.example.notes.web.thymeleaf.user;

import com.example.notes.user.model.values.Password;
import com.example.notes.user.model.values.Username;
import com.example.notes.user.service.CreateUserService;
import com.example.notes.user.service.UsernameTakenException;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Objects;

@Controller
class SignUpController {

    private static final String VIEWS_SIGN_UP_FORM = "users/signup";

    private final CreateUserService createUserService;

    public SignUpController(CreateUserService createUserService) {
        this.createUserService = createUserService;
    }

    @InitBinder("signUpForm")
    public void initSignUpFormBinder(WebDataBinder dataBinder) {
        dataBinder.setValidator(new SignUpFormValidator());
        dataBinder.setAllowedFields("username", "password");
    }

    @GetMapping("/signup")
    public String initCreationForm(Model model) {
        SignUpForm signUpForm = new SignUpForm();
        model.addAttribute("signUpForm", signUpForm);
        return VIEWS_SIGN_UP_FORM;
    }

    @PostMapping("/signup")
    public String processCreationForm(@Valid SignUpForm signUpForm, BindingResult bindingResult, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return VIEWS_SIGN_UP_FORM;
        }
        String typedUsername = Objects.requireNonNull(signUpForm.getUsername());
        Username username = new Username(typedUsername);
        String typedPassword = Objects.requireNonNull(signUpForm.getPassword());
        Password password = new Password(typedPassword);
        try {
            this.createUserService.create(username, password);
            redirectAttributes.addFlashAttribute("message", "signup.success");
            return "redirect:/login";
        } catch (UsernameTakenException exception) {
            Object[] messageArguments = {typedUsername};
            bindingResult.rejectValue("username", "signup.username.taken", messageArguments, exception.getMessage());
            return VIEWS_SIGN_UP_FORM;
        }
    }
}
