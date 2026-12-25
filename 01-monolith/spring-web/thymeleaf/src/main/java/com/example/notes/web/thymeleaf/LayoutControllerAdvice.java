package com.example.notes.web.thymeleaf;

import com.example.notes.user.model.entity.User;
import com.example.notes.user.model.values.UserId;
import com.example.notes.user.model.values.Username;
import com.example.notes.user.service.ReadUserService;
import com.example.notes.web.thymeleaf.user.LogoutForm;
import com.example.notes.web.thymeleaf.user.UserWebConstants;
import org.jspecify.annotations.Nullable;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.security.Principal;

@ControllerAdvice(basePackageClasses = LayoutControllerAdvice.class)
public class LayoutControllerAdvice {

    private final ReadUserService readUserService;

    public LayoutControllerAdvice(ReadUserService readUserService) {
        this.readUserService = readUserService;
    }

    @Nullable
    @ModelAttribute(WebConstants.SIGNED_IN_USERNAME_ATTRIBUTE)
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

    @ModelAttribute(UserWebConstants.LOGOUT_FORM_ATTRIBUTE)
    public LogoutForm logoutForm() {
        return new LogoutForm();
    }
}
