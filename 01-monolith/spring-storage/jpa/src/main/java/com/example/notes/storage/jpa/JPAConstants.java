package com.example.notes.storage.jpa;

public final class JPAConstants {

    public static final String USER = "user";
    public static final String NOTE = "note";

    public static final String UUID = "uuid";
    public static final String VERSION = "version";
    public static final String CREATED_AT = "created_at";
    public static final String UPDATED_AT = "updated_at";
    public static final String USERNAME = "username";
    public static final String NORMALIZED_USERNAME = "normalized_username";
    public static final String PASSWORD_HASH = "password_hash";
    public static final String CONTENT = "content";
    public static final String CREATOR_UUID = "creator_uuid";

    // milliseconds, as in the schemas
    public static final int DATE_PRECISION = 3;

    private JPAConstants() {

    }
}
