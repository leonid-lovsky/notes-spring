package com.example.notes.user.web.thymeleaf;

import com.example.notes.user.domain.User;
import com.example.notes.user.domain.UserId;
import com.example.notes.user.service.ReadUserService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;

@Controller
class AccountController {

    private final ReadUserService readUserService;

    public AccountController(ReadUserService readUserService) {
        this.readUserService = readUserService;
    }

    @GetMapping("/account")
    public String showAccount(Principal principal, Model model) {
        UserId userId = UserId.parse(principal.getName());
        User user = this.readUserService.readById(userId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        model.addAttribute("user", user);
        return "users/accountDetails";
    }
}
