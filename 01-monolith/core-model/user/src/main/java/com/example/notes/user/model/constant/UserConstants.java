package com.example.notes.user.model.constant;

public final class UserConstants {

    public static final String ID_NULL_MESSAGE = "id must not be null";
    public static final String VERSION_NULL_MESSAGE = "version must not be null";
    public static final String CREATED_AT_NULL_MESSAGE = "createdAt must not be null";
    public static final String UPDATED_AT_NULL_MESSAGE = "updatedAt must not be null";

    public static final int USERNAME_MAX_LENGTH = 32;
    public static final String USERNAME_NULL_MESSAGE = "username must not be null";
    public static final String USERNAME_TAKEN_MESSAGE = "Username %s is already taken";

    public static final int PASSWORD_MIN_LENGTH = 8;
    public static final int PASSWORD_MAX_LENGTH = 64;
    public static final int PASSWORD_HASH_MAX_LENGTH = 500;
    public static final String HIDDEN_PASSWORD = "Password[hidden]";
    public static final String HIDDEN_PASSWORD_HASH = "PasswordHash[hidden]";
    public static final String PASSWORD_HASH_NULL_MESSAGE = "passwordHash must not be null";

    public static final String USER_NOT_FOUND_MESSAGE = "User %s not found";

    private UserConstants() {

    }
}
