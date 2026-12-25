package com.example.notes.note.storage;

import com.example.notes.note.model.entity.Note;

public interface UpdateNoteStorage {

    NoteUpdate update(Note note);
}
