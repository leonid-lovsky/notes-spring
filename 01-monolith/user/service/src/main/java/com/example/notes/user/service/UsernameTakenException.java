package com.example.notes.user.service;

import com.example.notes.user.domain.Username;

public class UsernameTakenException extends RuntimeException {

    private final transient Username username;

    public UsernameTakenException(Username username) {
        super("Username %s is already taken".formatted(username.value()));
        this.username = username;
    }

    public Username username() {
        return this.username;
    }
}
