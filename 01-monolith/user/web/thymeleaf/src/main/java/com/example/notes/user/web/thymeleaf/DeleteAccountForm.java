package com.example.notes.user.web.thymeleaf;

import org.jspecify.annotations.Nullable;

public class DeleteAccountForm {

    @Nullable
    private String password;

    @Nullable
    public String getPassword() {
        return this.password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
