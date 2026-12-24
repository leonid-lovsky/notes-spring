package com.example.notes.user;

public class UsernameTakenException extends RuntimeException {

    public UsernameTakenException(Username username) {
        super(UserConstants.USERNAME_TAKEN_MESSAGE.formatted(username.value()));
    }
}
