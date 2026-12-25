package com.example.notes.note.model.constant;

public final class NoteConstants {

    public static final String ID_NULL_MESSAGE = "id must not be null";
    public static final String VERSION_NULL_MESSAGE = "version must not be null";
    public static final String CREATED_AT_NULL_MESSAGE = "createdAt must not be null";
    public static final String UPDATED_AT_NULL_MESSAGE = "updatedAt must not be null";

    public static final int CONTENT_MAX_LENGTH = 100_000;
    public static final String HIDDEN_CONTENT = "NoteContent[hidden]";
    public static final String CONTENT_NULL_MESSAGE = "content must not be null";
    public static final String CREATOR_NULL_MESSAGE = "creatorId must not be null";

    private NoteConstants() {

    }
}
