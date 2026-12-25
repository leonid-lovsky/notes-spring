package com.example.notes.user.model.constants;

@SuppressWarnings("java:S1214")
public interface UserConstants {

    int USERNAME_MAX_CHARACTERS = 32;
    String USERNAME_NULL_MESSAGE = "username must not be null";
    String USERNAME_TAKEN_MESSAGE = "Username %s is already taken";

    int PASSWORD_MIN_CHARACTERS = 8;
    int PASSWORD_MAX_CHARACTERS = 64;
    int PASSWORD_HASH_MAX_LENGTH = 500;
    String HIDDEN_PASSWORD = "Password[hidden]";
    String HIDDEN_PASSWORD_HASH = "PasswordHash[hidden]";
    String PASSWORD_HASH_NULL_MESSAGE = "passwordHash must not be null";

    String USER_NOT_FOUND_MESSAGE = "User %s not found";
}
