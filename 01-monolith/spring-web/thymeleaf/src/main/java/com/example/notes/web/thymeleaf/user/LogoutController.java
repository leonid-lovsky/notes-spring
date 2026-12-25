package com.example.notes.web.thymeleaf.user;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
class LogoutController {

    @GetMapping(UserWebConstants.LOGOUT_URL)
    public String initLogoutForm() {
        return UserWebConstants.LOGOUT_VIEW;
    }
}
