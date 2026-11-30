package com.example.notes;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class SignUpController {

    private final UserService userService;

    public SignUpController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/signup")
    public String signUpPage(Model model) {
        SignUpForm signUpForm = new SignUpForm();
        model.addAttribute("signUpForm", signUpForm);
        return "signup";
    }

    @PostMapping("/signup")
    public String signUp(@ModelAttribute SignUpForm signUpForm, BindingResult bindingResult, RedirectAttributes redirectAttributes) {
        try {
            User user = this.userService.create(signUpForm.getUsername());
            String message = "Signed up as " + user.getUsername();
            redirectAttributes.addFlashAttribute("message", message);
            return "redirect:/signup";
        } catch (UsernameTakenException exception) {
            bindingResult.rejectValue("username", "taken", exception.getMessage());
            return "signup";
        } catch (InvalidUsernameException exception) {
            bindingResult.rejectValue("username", "invalid", exception.getMessage());
            return "signup";
        }
    }
}
