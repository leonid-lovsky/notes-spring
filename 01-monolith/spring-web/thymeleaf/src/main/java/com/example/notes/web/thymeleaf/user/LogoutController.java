package com.example.notes.web.thymeleaf.user;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LogoutController {

    @GetMapping(UserWebConstants.LOGOUT_URL)
    public String logoutPage() {
        return UserWebConstants.LOGOUT_VIEW;
    }
}
