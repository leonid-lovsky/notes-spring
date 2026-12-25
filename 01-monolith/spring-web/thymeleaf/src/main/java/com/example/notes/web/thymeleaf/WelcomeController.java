package com.example.notes.web.thymeleaf;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class WelcomeController {

    @GetMapping(WebConstants.WELCOME_URL)
    public String welcomePage() {
        return WebConstants.WELCOME_VIEW;
    }
}
