package com.example.notes;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class SignUpController {

    private final UserService userService;

    public SignUpController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/signup")
    public String signUpPage() {
        return "signup";
    }

    @PostMapping("/signup")
    public String signUp(@RequestParam String username, RedirectAttributes redirectAttributes) {
        User user = userService.create(username);
        String message = "Signed up as " + user.getUsername();
        redirectAttributes.addFlashAttribute("message", message);
        return "redirect:/signup";
    }
}
