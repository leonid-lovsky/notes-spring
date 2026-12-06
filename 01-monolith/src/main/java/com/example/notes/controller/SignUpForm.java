package com.example.notes.controller;

import com.example.notes.model.Password;
import com.example.notes.model.Username;

public class SignUpForm {

    @Username
    private String username;

    @Password
    private String password;

    public String getUsername() {
        return this.username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return this.password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
