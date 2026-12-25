package com.example.notes.service.note;

import com.example.notes.common.model.values.EntityCreatedAt;
import com.example.notes.note.model.values.NoteContent;

import java.time.Instant;

@SuppressWarnings("java:S1214")
interface NoteTestConstants {

    NoteContent CONTENT = new NoteContent("Купить молоко 😀");
    Instant CREATED_AT = Instant.parse("2026-12-19T10:15:30.123Z");
    EntityCreatedAt NOTE_CREATED_AT = new EntityCreatedAt(CREATED_AT);
}
