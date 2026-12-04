package com.example.notes.controller;

import com.example.notes.model.Username;

public class SignUpForm {

    @Username
    private String username;

    public String getUsername() {
        return this.username;
    }

    public void setUsername(String username) {
        this.username = username;
    }
}
