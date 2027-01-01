package com.example.notes.user.web.thymeleaf;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
class LogoutController {

    @GetMapping("/logout")
    public String initLogoutForm() {
        return "users/logout";
    }
}
