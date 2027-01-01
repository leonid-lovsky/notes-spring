package com.example.notes.user.web.thymeleaf;

import com.example.notes.user.domain.User;
import com.example.notes.user.domain.UserId;
import com.example.notes.user.domain.Username;
import com.example.notes.user.service.ReadUserService;
import org.jspecify.annotations.Nullable;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.security.Principal;

@ControllerAdvice("com.example.notes")
class LayoutControllerAdvice {

    private final ReadUserService readUserService;

    public LayoutControllerAdvice(ReadUserService readUserService) {
        this.readUserService = readUserService;
    }

    @Nullable
    @ModelAttribute("signedInUsername")
    public String signedInUsername(@Nullable Principal principal) {
        if (principal == null) {
            return null;
        }
        UserId userId = UserId.parse(principal.getName());
        return this.readUserService.readById(userId)
            .map(User::username)
            .map(Username::value)
            .orElse(null);
    }

    @ModelAttribute("logoutForm")
    public LogoutForm logoutForm() {
        return new LogoutForm();
    }
}
