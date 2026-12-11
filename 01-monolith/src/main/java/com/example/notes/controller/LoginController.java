package com.example.notes.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LoginController {

    @GetMapping(WebConstants.LOGIN_URL)
    public String loginPage() {
        return WebConstants.LOGIN_VIEW;
    }

    @GetMapping(WebConstants.LOGOUT_URL)
    public String logoutPage() {
        return WebConstants.LOGOUT_VIEW;
    }
}
