package com.example.notes.core.storage.jpa;

@SuppressWarnings("java:S1214")
public interface JPAConstants {

    String USER = "user";
    String NOTE = "note";

    String UUID = "uuid";
    String VERSION = "version";
    String CREATED_AT = "created_at";
    String UPDATED_AT = "updated_at";
    String USERNAME = "username";
    String NORMALIZED_USERNAME = "normalized_username";
    String PASSWORD_HASH = "password_hash";
    String CONTENT = "content";
    String CREATOR_UUID = "creator_uuid";

    int MILLISECOND_PRECISION = 3;
    int PASSWORD_HASH_MAX_CHARACTERS = 500;
}
