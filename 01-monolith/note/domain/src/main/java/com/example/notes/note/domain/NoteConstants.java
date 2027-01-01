package com.example.notes.note.domain;

@SuppressWarnings("java:S1214")
interface NoteConstants {

    String TEXT_CHARACTERS = "[^\\x00\\p{Cs}]*";

    String VALUE_NULL_MESSAGE = "value must not be null";
    String ID_NULL_MESSAGE = "id must not be null";
    String CONTENT_NULL_MESSAGE = "content must not be null";
    String CREATOR_NULL_MESSAGE = "creatorId must not be null";
    String VERSION_NULL_MESSAGE = "version must not be null";
    String CREATED_AT_NULL_MESSAGE = "createdAt must not be null";
    String UPDATED_AT_NULL_MESSAGE = "updatedAt must not be null";
    String UPDATED_BEFORE_CREATED_MESSAGE = "updatedAt %s must not be before createdAt %s";

    String HIDDEN_CONTENT = "NoteContent[hidden]";
}
