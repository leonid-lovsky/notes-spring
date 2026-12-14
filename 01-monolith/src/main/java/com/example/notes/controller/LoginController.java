package com.example.notes.controller;

import com.example.notes.page.LoginForm;
import com.example.notes.page.LoginPage;
import com.example.notes.page.LogoutForm;
import com.example.notes.page.LogoutPage;
import com.example.notes.page.Message;
import com.example.notes.page.MessageType;
import com.example.notes.page.PageConstants;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Controller
public class LoginController {

    @GetMapping(WebConstants.LOGIN_URL)
    public String loginPage(@RequestParam Map<String, String> parameters, Model model) {
        List<Message> messages = new ArrayList<>();
        if (parameters.containsKey(WebConstants.LOGIN_REGISTERED_PARAMETER)) {
            Message registered = new Message(MessageType.SUCCESS, PageConstants.LOGIN_REGISTERED);
            messages.add(registered);
        }
        if (parameters.containsKey(WebConstants.LOGIN_LOGOUT_PARAMETER)) {
            Message logout = new Message(MessageType.SUCCESS, PageConstants.LOGIN_LOGOUT);
            messages.add(logout);
        }
        if (parameters.containsKey(WebConstants.LOGIN_ERROR_PARAMETER)) {
            Message error = new Message(MessageType.ERROR, PageConstants.LOGIN_ERROR);
            messages.add(error);
        }
        if (parameters.containsKey(WebConstants.LOGIN_UNAVAILABLE_PARAMETER)) {
            Message unavailable = new Message(MessageType.ERROR, PageConstants.LOGIN_UNAVAILABLE);
            messages.add(unavailable);
        }
        LoginPage loginPage = new LoginPage(messages);
        LoginForm loginForm = new LoginForm();
        model.addAttribute(WebConstants.PAGE_ATTRIBUTE, loginPage);
        model.addAttribute(WebConstants.LOGIN_FORM_ATTRIBUTE, loginForm);
        return WebConstants.LOGIN_VIEW;
    }

    @GetMapping(WebConstants.LOGOUT_URL)
    public String logoutPage(Model model) {
        LogoutPage logoutPage = new LogoutPage();
        LogoutForm logoutForm = new LogoutForm();
        model.addAttribute(WebConstants.PAGE_ATTRIBUTE, logoutPage);
        model.addAttribute(WebConstants.LOGOUT_FORM_ATTRIBUTE, logoutForm);
        return WebConstants.LOGOUT_VIEW;
    }
}
