package com.example.notes.web.thymeleaf.user;

import org.jspecify.annotations.Nullable;

public class SignUpForm {

    @Nullable
    private String username;

    @Nullable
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
