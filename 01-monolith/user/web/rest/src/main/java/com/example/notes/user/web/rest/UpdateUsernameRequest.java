package com.example.notes.user.web.rest;

import jakarta.validation.constraints.NotNull;

record UpdateUsernameRequest(@NotNull String username) {

    @Override
    public String toString() {
        return "UpdateUsernameRequest[hidden]";
    }
}
