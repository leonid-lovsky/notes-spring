package com.example.notes.user.domain;

@SuppressWarnings("java:S1214")
public interface UserConstants {

    int USERNAME_MAX_CHARACTERS = 32;
    String USERNAME_CHARACTERS = "[A-Za-z0-9-]+";
    String USERNAME_FIRST_LETTER = "[A-Za-z].*";
    String HYPHEN = "-";
    String DOUBLE_HYPHEN = "--";

    int PASSWORD_MIN_CHARACTERS = 8;
    int PASSWORD_MAX_CHARACTERS = 64;
    String PASSWORD_CHARACTERS = "[A-Za-z0-9\\p{Punct} ]+";

    String VALUE_NULL_MESSAGE = "value must not be null";
    String ID_NULL_MESSAGE = "id must not be null";
    String USERNAME_NULL_MESSAGE = "username must not be null";
    String VERSION_NULL_MESSAGE = "version must not be null";
    String CREATED_AT_NULL_MESSAGE = "createdAt must not be null";
    String UPDATED_AT_NULL_MESSAGE = "updatedAt must not be null";
    String UPDATED_BEFORE_CREATED_MESSAGE = "updatedAt %s must not be before createdAt %s";

    String HIDDEN_USERNAME = "Username[hidden]";
    String HIDDEN_NORMALIZED_USERNAME = "NormalizedUsername[hidden]";
    String HIDDEN_PASSWORD = "Password[hidden]";
    String HIDDEN_PASSWORD_HASH = "PasswordHash[hidden]";
}
