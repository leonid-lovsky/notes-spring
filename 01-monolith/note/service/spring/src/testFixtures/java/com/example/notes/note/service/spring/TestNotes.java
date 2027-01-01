package com.example.notes.note.service.spring;

import com.example.notes.note.domain.Note;
import com.example.notes.note.domain.NoteCreatorId;
import com.example.notes.note.domain.NoteId;
import com.example.notes.note.storage.CreateNoteStorage;
import com.example.notes.note.storage.ReadNoteStorage;
import com.example.notes.user.domain.User;

import java.util.UUID;

record TestNotes(CreateNoteStorage createNoteStorage, ReadNoteStorage readNoteStorage) {

    Note newNote(User creator) {
        UUID noteUuid = UUID.randomUUID();
        NoteId noteId = new NoteId(noteUuid);
        NoteCreatorId creatorId = new NoteCreatorId(creator.id().value());
        return new Note(noteId, NoteTestConstants.CONTENT, creatorId, NoteTestConstants.NOTE_CREATED_AT);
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
