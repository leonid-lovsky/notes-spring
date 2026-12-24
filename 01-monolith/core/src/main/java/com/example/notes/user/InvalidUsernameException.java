package com.example.notes.user;

import java.util.Set;

public class InvalidUsernameException extends RuntimeException {

    public InvalidUsernameException(String username, Set<UsernameRule> brokenRules) {
        super(UserConstants.USERNAME_INVALID_MESSAGE.formatted(username, brokenRules));
    }
}
