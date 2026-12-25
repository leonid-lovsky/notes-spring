package com.example.notes.web.thymeleaf.user;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LoginController {

    @GetMapping(UserWebConstants.LOGIN_URL)
    public String loginPage(Model model) {
        LoginForm loginForm = new LoginForm();
        model.addAttribute(UserWebConstants.LOGIN_FORM_ATTRIBUTE, loginForm);
        return UserWebConstants.LOGIN_VIEW;
    }
}
