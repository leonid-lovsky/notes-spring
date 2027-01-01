package com.example.notes.note.storage;

import com.example.notes.note.model.Note;

public interface CreateNoteStorage {

    NoteCreation create(Note note);
}
