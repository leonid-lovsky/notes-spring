package com.example.notes.note.web.rest;

import com.example.notes.note.domain.Note;

import java.time.Instant;
import java.util.UUID;

record NoteResponse(UUID id, Long version, String content, Instant createdAt, Instant updatedAt) {

    static NoteResponse from(Note note) {
        return new NoteResponse(note.id().value(), note.version().value(), note.content().value(), note.createdAt().value(), note.updatedAt().value());
    }

    @Override
    public String toString() {
        return "NoteResponse[hidden]";
    }
}
