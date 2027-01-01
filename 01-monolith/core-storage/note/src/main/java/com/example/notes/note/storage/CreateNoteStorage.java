package com.example.notes.note.storage;

import com.example.notes.note.domain.Note;

public interface CreateNoteStorage {

    NoteCreation create(Note note);
}
