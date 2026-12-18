package com.example.notes.controller;

import com.example.notes.model.Password;
import com.example.notes.model.Username;
import org.jspecify.annotations.Nullable;

public class SignUpForm {

    @Nullable
    @Username
    private String username;

    @Nullable
    @Password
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
