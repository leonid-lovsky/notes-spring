package com.example.notes.note;

final class NoteConstants {

    static final int CONTENT_MAX_LENGTH = 100_000;
    // PostgreSQL refuses the character with the code zero, and every store silently replaces half of a surrogate pair
    static final String CONTENT_CHARACTERS_PATTERN = "[^\\x00\\p{Cs}]*";
    static final String CONTENT_INVALID_MESSAGE = "Invalid content of a note";
    static final String CONTENT_NULL_MESSAGE = "content must not be null";
    static final String CREATOR_NULL_MESSAGE = "creatorUUID must not be null";

    private NoteConstants() {

    }
}
