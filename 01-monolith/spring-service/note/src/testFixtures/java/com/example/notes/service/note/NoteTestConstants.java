package com.example.notes.service.note;

import com.example.notes.common.model.EntityCreatedAt;
import com.example.notes.note.model.NoteContent;

import java.time.Instant;

@SuppressWarnings("java:S1214")
interface NoteTestConstants {

    NoteContent CONTENT = new NoteContent("Купить молоко 😀");
    Instant CREATED_AT = Instant.parse("2026-12-19T10:15:30.123Z");
    EntityCreatedAt NOTE_CREATED_AT = new EntityCreatedAt(CREATED_AT);
}
