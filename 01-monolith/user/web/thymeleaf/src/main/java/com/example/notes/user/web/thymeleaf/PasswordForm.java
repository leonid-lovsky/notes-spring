package com.example.notes.user.web.thymeleaf;

import org.jspecify.annotations.Nullable;

public class PasswordForm {

    @Nullable
    private String currentPassword;

    @Nullable
    private String newPassword;

    @Nullable
    public String getCurrentPassword() {
        return this.currentPassword;
    }

    public void setCurrentPassword(String currentPassword) {
        this.currentPassword = currentPassword;
    }

    @Nullable
    public String getNewPassword() {
        return this.newPassword;
    }

    public void setNewPassword(String newPassword) {
        this.newPassword = newPassword;
    }
}
