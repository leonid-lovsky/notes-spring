package com.example.notes.web.thymeleaf.user;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
class LogoutController {

    @GetMapping("/logout")
    public String initLogoutForm() {
        return "users/logout";
    }
}
