package com.example.notes.user;

public class UsernameTakenException extends RuntimeException {

    public UsernameTakenException(String username) {
        super(UserConstants.USERNAME_TAKEN_MESSAGE.formatted(username));
    }
}
