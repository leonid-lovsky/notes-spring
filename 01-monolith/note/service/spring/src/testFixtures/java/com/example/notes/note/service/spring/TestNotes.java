package com.example.notes.note.service.spring;

import com.example.notes.note.domain.Note;
import com.example.notes.note.domain.NoteCreatedAt;
import com.example.notes.note.domain.NoteContent;
import com.example.notes.note.domain.NoteCreatorId;
import com.example.notes.note.domain.NoteId;
import com.example.notes.note.storage.CreateNoteStorage;
import com.example.notes.note.storage.ReadNoteStorage;

import java.time.Instant;
import java.util.UUID;

record TestNotes(CreateNoteStorage createNoteStorage, ReadNoteStorage readNoteStorage) {

    private static final NoteContent CONTENT = new NoteContent("Купить молоко 😀");
    private static final NoteCreatedAt CREATED_AT = new NoteCreatedAt(Instant.parse("2026-12-19T10:15:30.123Z"));

    NoteCreatorId newCreatorId() {
        UUID creatorUUID = UUID.randomUUID();
        return new NoteCreatorId(creatorUUID);
    }

    Note newNote(NoteCreatorId creatorId) {
        UUID noteUUID = UUID.randomUUID();
        NoteId noteId = new NoteId(noteUUID);
        return new Note(noteId, CONTENT, creatorId, CREATED_AT);
    }

    Note createNote(NoteCreatorId creatorId) {
        Note note = this.newNote(creatorId);
        this.createNoteStorage.create(note);
        return note;
    }

    Note storedNote(Note note) {
        return this.readNoteStorage.readById(note.id()).orElseThrow();
    }
}
