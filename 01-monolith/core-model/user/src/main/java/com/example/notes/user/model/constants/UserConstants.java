package com.example.notes.user.model.constants;

@SuppressWarnings("java:S1214")
public interface UserConstants {

    String USER_AS_TEXT = "User[id=%s, version=%s, createdAt=%s, updatedAt=%s, username=%s]";

    int USERNAME_MAX_CHARACTERS = 32;
    String USERNAME_NULL_MESSAGE = "username must not be null";

    int PASSWORD_MIN_CHARACTERS = 8;
    int PASSWORD_MAX_CHARACTERS = 64;
    String HIDDEN_PASSWORD = "Password[hidden]";
    String HIDDEN_PASSWORD_HASH = "PasswordHash[hidden]";
}
