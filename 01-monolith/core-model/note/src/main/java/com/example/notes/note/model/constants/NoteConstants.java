package com.example.notes.note.model.constants;

@SuppressWarnings("java:S1214")
public interface NoteConstants {

    String NOTE_AS_TEXT = "Note[id=%s, version=%s, createdAt=%s, updatedAt=%s, content=%s, creatorId=%s]";
    String HIDDEN_CONTENT = "NoteContent[hidden]";
    String CONTENT_NULL_MESSAGE = "content must not be null";
    String CREATOR_NULL_MESSAGE = "creatorId must not be null";
}
