package com.example.notes.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;

@Controller
public class LoginController {

    @GetMapping(WebConstants.LOGIN_URL)
    public String loginPage(Model model) {
        LoginForm loginForm = new LoginForm();
        model.addAttribute(WebConstants.LOGIN_FORM_ATTRIBUTE, loginForm);
        return WebConstants.LOGIN_VIEW;
    }

    @GetMapping(value = WebConstants.LOGIN_URL, params = WebConstants.LOGIN_ERROR_PARAMETER)
    public String loginErrorPage(@ModelAttribute(name = WebConstants.LOGIN_FORM_ATTRIBUTE, binding = false) LoginForm loginForm, BindingResult bindingResult) {
        bindingResult.reject(WebConstants.LOGIN_ERROR_CODE);
        return WebConstants.LOGIN_VIEW;
    }

    @GetMapping(value = WebConstants.LOGIN_URL, params = WebConstants.LOGIN_UNAVAILABLE_PARAMETER)
    public String loginUnavailablePage(@ModelAttribute(name = WebConstants.LOGIN_FORM_ATTRIBUTE, binding = false) LoginForm loginForm, BindingResult bindingResult) {
        bindingResult.reject(WebConstants.LOGIN_UNAVAILABLE_CODE);
        return WebConstants.LOGIN_VIEW;
    }

    @GetMapping(WebConstants.LOGOUT_URL)
    public String logoutPage(Model model) {
        LogoutForm logoutForm = new LogoutForm();
        model.addAttribute(WebConstants.LOGOUT_FORM_ATTRIBUTE, logoutForm);
        return WebConstants.LOGOUT_VIEW;
    }
}
