package com.example.notes.user.storage.jpa;

@SuppressWarnings("java:S1214")
interface JpaUserConstants {

    String USER = "user";

    String USERNAME = "username";
    String NORMALIZED_USERNAME = "normalized_username";
    String PASSWORD_HASH = "password_hash";

    int PASSWORD_HASH_MAX_CHARACTERS = 500;
}
