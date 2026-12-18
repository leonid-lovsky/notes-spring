package com.example.notes.model;

public class UsernameTakenException extends RuntimeException {

    public UsernameTakenException(String username) {
        super(ModelConstants.USERNAME_TAKEN_MESSAGE.formatted(username));
    }
}
