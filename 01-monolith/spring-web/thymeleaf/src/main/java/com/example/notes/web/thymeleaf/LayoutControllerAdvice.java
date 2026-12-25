package com.example.notes.web.thymeleaf;

import com.example.notes.user.model.User;
import com.example.notes.user.model.UserId;
import com.example.notes.user.model.Username;
import com.example.notes.user.port.in.ReadUserUseCase;
import com.example.notes.web.thymeleaf.user.LogoutForm;
import com.example.notes.web.thymeleaf.user.UserWebConstants;
import org.jspecify.annotations.Nullable;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.security.Principal;

@ControllerAdvice(basePackageClasses = LayoutControllerAdvice.class)
public class LayoutControllerAdvice {

    private final ReadUserUseCase readUserUseCase;

    public LayoutControllerAdvice(ReadUserUseCase readUserUseCase) {
        this.readUserUseCase = readUserUseCase;
    }

    @Nullable
    @ModelAttribute(WebConstants.SIGNED_IN_USERNAME_ATTRIBUTE)
    public String signedInUsername(@Nullable Principal principal) {
        if (principal == null) {
            return null;
        }
        UserId userId = UserId.parse(principal.getName());
        return this.readUserUseCase.readById(userId)
            .map(User::getUsername)
            .map(Username::value)
            .orElse(null);
    }

    @ModelAttribute(UserWebConstants.LOGOUT_FORM_ATTRIBUTE)
    public LogoutForm logoutForm() {
        return new LogoutForm();
    }
}
