package com.example.notes.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LoginController {

    @GetMapping(WebConstants.LOGIN_PATH)
    public String loginPage() {
        return WebConstants.LOGIN_VIEW;
    }

    @GetMapping(WebConstants.LOGOUT_PATH)
    public String logoutPage() {
        return WebConstants.LOGOUT_VIEW;
    }
}
