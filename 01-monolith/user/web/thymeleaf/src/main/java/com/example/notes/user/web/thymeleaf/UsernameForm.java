package com.example.notes.user.web.thymeleaf;

import org.jspecify.annotations.Nullable;

public class UsernameForm {

    @Nullable
    private String username;

    @Nullable
    public String getUsername() {
        return this.username;
    }

    public void setUsername(String username) {
        this.username = username;
    }
}
