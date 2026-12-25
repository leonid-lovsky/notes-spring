package com.example.notes.user.model.constants;

public final class UserConstants {

    public static final int USERNAME_MAX_CHARACTERS = 32;
    public static final String USERNAME_NULL_MESSAGE = "username must not be null";
    public static final String USERNAME_TAKEN_MESSAGE = "Username %s is already taken";

    public static final int PASSWORD_MIN_CHARACTERS = 8;
    public static final int PASSWORD_MAX_CHARACTERS = 64;
    public static final int PASSWORD_HASH_MAX_LENGTH = 500;
    public static final String HIDDEN_PASSWORD = "Password[hidden]";
    public static final String HIDDEN_PASSWORD_HASH = "PasswordHash[hidden]";
    public static final String PASSWORD_HASH_NULL_MESSAGE = "passwordHash must not be null";

    public static final String USER_NOT_FOUND_MESSAGE = "User %s not found";

    private UserConstants() {

    }
}
