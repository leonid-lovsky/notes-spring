package com.example.notes.web.thymeleaf.user;

import com.example.notes.user.ValidPassword;
import com.example.notes.user.ValidUsername;
import org.jspecify.annotations.Nullable;

public class SignUpForm {

    @Nullable
    @ValidUsername
    private String username;

    @Nullable
    @ValidPassword
    private String password;

    @Nullable
    public String getUsername() {
        return this.username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    @Nullable
    public String getPassword() {
        return this.password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
