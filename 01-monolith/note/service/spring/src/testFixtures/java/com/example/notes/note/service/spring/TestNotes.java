package com.example.notes.note.service.spring;

import java.time.Instant;
import com.example.notes.note.domain.Note;
import com.example.notes.note.domain.NoteCreatedAt;
import com.example.notes.note.domain.NoteContent;
import com.example.notes.note.domain.NoteCreatorId;
import com.example.notes.note.domain.NoteId;
import com.example.notes.note.storage.CreateNoteStorage;
import com.example.notes.note.storage.ReadNoteStorage;
import com.example.notes.user.domain.User;

import java.util.UUID;

record TestNotes(CreateNoteStorage createNoteStorage, ReadNoteStorage readNoteStorage) {

    private static final NoteContent CONTENT = new NoteContent("Купить молоко 😀");
    private static final NoteCreatedAt CREATED_AT = new NoteCreatedAt(Instant.parse("2026-12-19T10:15:30.123Z"));

    Note newNote(User creator) {
        UUID noteUUID = UUID.randomUUID();
        NoteId noteId = new NoteId(noteUUID);
        NoteCreatorId creatorId = new NoteCreatorId(creator.id().value());
        return new Note(noteId, CONTENT, creatorId, CREATED_AT);
    }

    Note createNote(User creator) {
        Note note = this.newNote(creator);
        this.createNoteStorage.create(note);
        return note;
    }

    Note storedNote(Note note) {
        return this.readNoteStorage.readById(note.id()).orElseThrow();
    }
}
