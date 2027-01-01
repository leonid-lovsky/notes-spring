package com.example.notes.user.web.rest;

import jakarta.validation.constraints.NotNull;

record UpdatePasswordRequest(@NotNull String currentPassword, @NotNull String newPassword) {

    @Override
    public String toString() {
        return "UpdatePasswordRequest[hidden]";
    }
}
