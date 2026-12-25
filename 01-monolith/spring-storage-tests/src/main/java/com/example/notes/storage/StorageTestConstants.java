package com.example.notes.storage;

import com.example.notes.common.model.values.EntityCreatedAt;
import com.example.notes.note.model.values.NoteContent;
import com.example.notes.user.model.values.PasswordHash;

import java.time.Instant;

@SuppressWarnings("java:S1214")
interface StorageTestConstants {

    PasswordHash PASSWORD_HASH = new PasswordHash("{noop}correct horse");
    NoteContent CONTENT = new NoteContent("Купить молоко 😀");
    Instant CREATED_AT = Instant.parse("2026-12-19T10:15:30.123Z");
    EntityCreatedAt USER_CREATED_AT = new EntityCreatedAt(CREATED_AT);
    EntityCreatedAt NOTE_CREATED_AT = new EntityCreatedAt(CREATED_AT);
}
