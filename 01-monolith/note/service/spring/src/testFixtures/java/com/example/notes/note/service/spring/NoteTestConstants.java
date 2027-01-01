package com.example.notes.note.service.spring;

import com.example.notes.note.domain.NoteCreatedAt;
import com.example.notes.note.domain.NoteContent;

import java.time.Instant;

@SuppressWarnings("java:S1214")
interface NoteTestConstants {

    NoteContent CONTENT = new NoteContent("Купить молоко 😀");
    Instant CREATED_AT = Instant.parse("2026-12-19T10:15:30.123Z");
    NoteCreatedAt NOTE_CREATED_AT = new NoteCreatedAt(CREATED_AT);
}
