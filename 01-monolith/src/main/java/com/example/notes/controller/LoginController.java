package com.example.notes.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LoginController {

    @GetMapping(WebConstants.LOGIN_URL)
    public String loginPage(Model model) {
        LoginForm loginForm = new LoginForm();
        model.addAttribute(WebConstants.LOGIN_FORM_ATTRIBUTE, loginForm);
        return WebConstants.LOGIN_VIEW;
    }

    @GetMapping(WebConstants.LOGOUT_URL)
    public String logoutPage(Model model) {
        LogoutForm logoutForm = new LogoutForm();
        model.addAttribute(WebConstants.LOGOUT_FORM_ATTRIBUTE, logoutForm);
        return WebConstants.LOGOUT_VIEW;
    }
}
