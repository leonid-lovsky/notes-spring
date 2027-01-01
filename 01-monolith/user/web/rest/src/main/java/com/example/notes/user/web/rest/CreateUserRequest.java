package com.example.notes.user.web.rest;

import jakarta.validation.constraints.NotNull;

record CreateUserRequest(@NotNull String username, @NotNull String password) {

    @Override
    public String toString() {
        return "CreateUserRequest[hidden]";
    }
}
