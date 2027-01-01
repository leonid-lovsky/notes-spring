package com.example.notes.user.service;

import com.example.notes.user.domain.Username;

public class UsernameTakenException extends RuntimeException {

    public UsernameTakenException(Username username) {
        super("Username %s is already taken".formatted(username.value()));
    }
}
