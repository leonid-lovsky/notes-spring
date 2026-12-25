package com.example.notes.user.model.constants;

@SuppressWarnings("java:S1214")
public interface UserConstants {

    int USERNAME_MAX_CHARACTERS = 32;
    String USERNAME_NULL_MESSAGE = "username must not be null";

    int PASSWORD_MIN_CHARACTERS = 8;
    int PASSWORD_MAX_CHARACTERS = 64;
    String HIDDEN_PASSWORD = "Password[hidden]";
    String HIDDEN_PASSWORD_HASH = "PasswordHash[hidden]";
    String PASSWORD_HASH_NULL_MESSAGE = "passwordHash must not be null";
}
