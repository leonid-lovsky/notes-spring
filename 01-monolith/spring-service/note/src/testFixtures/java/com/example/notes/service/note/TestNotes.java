package com.example.notes.service.note;

import com.example.notes.user.model.UserId;
import com.example.notes.common.model.Entity;
import com.example.notes.note.model.Note;
import com.example.notes.note.model.NoteCreatorId;
import com.example.notes.note.model.NoteId;
import com.example.notes.note.storage.CreateNoteStorage;
import com.example.notes.note.storage.ReadNoteStorage;
import com.example.notes.user.model.User;

import java.util.UUID;

record TestNotes(CreateNoteStorage createNoteStorage, ReadNoteStorage readNoteStorage) {

    Entity<Note, NoteId> newNote(Entity<User, UserId> creator) {
        UUID noteUUID = UUID.randomUUID();
        NoteId noteId = new NoteId(noteUUID);
        NoteCreatorId creatorId = new NoteCreatorId(creator.id().value());
        Note attributes = new Note(NoteTestConstants.CONTENT, creatorId);
        return new Entity<>(noteId, attributes, NoteTestConstants.NOTE_CREATED_AT);
    }

    Entity<Note, NoteId> createNote(Entity<User, UserId> creator) {
        Entity<Note, NoteId> note = this.newNote(creator);
        this.createNoteStorage.create(note);
        return note;
    }

    Entity<Note, NoteId> storedNote(Entity<Note, NoteId> note) {
        return this.readNoteStorage.readById(note.id()).orElseThrow();
    }
}
