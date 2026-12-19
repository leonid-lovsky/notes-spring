package com.example.notes.storage.jpa;

final class JPAConstants {

    static final String USER = "user";
    static final String NOTE = "note";

    static final String UUID = "uuid";
    static final String VERSION = "version";
    static final String CREATED_AT = "created_at";
    static final String UPDATED_AT = "updated_at";
    static final String USERNAME = "username";
    static final String NORMALIZED_USERNAME = "normalized_username";
    static final String PASSWORD_HASH = "password_hash";
    static final String CONTENT = "content";
    static final String CREATOR_UUID = "creator_uuid";

    // milliseconds, as in the schemas
    static final int DATE_PRECISION = 3;

    private JPAConstants() {

    }
}
