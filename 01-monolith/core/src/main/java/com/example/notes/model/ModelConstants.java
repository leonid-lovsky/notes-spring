package com.example.notes.model;

public final class ModelConstants {

    static final long INITIAL_VERSION = 0;
    static final String UUID_NULL_MESSAGE = "uuid must not be null";
    static final String CREATED_AT_NULL_MESSAGE = "createdAt must not be null";
    static final String UPDATED_AT_NULL_MESSAGE = "updatedAt must not be null";

    static final String NOTE_CONTENT_NULL_MESSAGE = "content must not be null";
    static final String NOTE_CREATOR_NULL_MESSAGE = "creatorUUID must not be null";

    public static final int USERNAME_MAX_LENGTH = 32;
    static final String USERNAME_CHARACTERS_PATTERN = "[a-zA-Z0-9-]*";
    static final String USERNAME_FIRST_LETTER_PATTERN = "[a-zA-Z].*";
    static final String USERNAME_DOUBLE_HYPHEN_PATTERN = "(?!.*--).*";
    static final String USERNAME_LAST_HYPHEN_PATTERN = "(?!.*-$).*";
    static final String USERNAME_INVALID_MESSAGE = "Invalid username";
    static final String USERNAME_NULL_MESSAGE = "username must not be null";
    static final String USERNAME_TAKEN_MESSAGE = "Username %s is already taken";

    public static final int PASSWORD_MIN_LENGTH = 8;
    public static final int PASSWORD_MAX_LENGTH = 64;
    public static final int PASSWORD_HASH_MAX_LENGTH = 500;
    static final String PASSWORD_CHARACTERS_PATTERN = "\\p{Print}*";
    static final String PASSWORD_INVALID_MESSAGE = "Invalid password";
    static final String PASSWORD_HASH_NULL_MESSAGE = "passwordHash must not be null";

    public static final String USER_NOT_FOUND_MESSAGE = "User %s not found";

    private ModelConstants() {

    }
}
