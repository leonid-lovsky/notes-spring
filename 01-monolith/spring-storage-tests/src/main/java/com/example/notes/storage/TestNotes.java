package com.example.notes.storage;

import com.example.notes.note.model.entity.Note;
import com.example.notes.note.model.values.NoteCreatorId;
import com.example.notes.note.model.values.NoteId;
import com.example.notes.note.storage.CreateNoteStorage;
import com.example.notes.note.storage.ReadNoteStorage;
import com.example.notes.user.model.entity.User;

import java.util.UUID;

record TestNotes(CreateNoteStorage createNoteStorage, ReadNoteStorage readNoteStorage) {

    Note newNote(User creator) {
        UUID noteUUID = UUID.randomUUID();
        NoteId noteId = new NoteId(noteUUID);
        NoteCreatorId creatorId = new NoteCreatorId(creator.id().value());
        return new Note(noteId, StorageTestConstants.NOTE_CREATED_AT, StorageTestConstants.CONTENT, creatorId);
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
