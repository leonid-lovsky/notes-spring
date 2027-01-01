package com.example.notes.note.storage;

import com.example.notes.note.domain.Note;

public interface UpdateNoteStorage {

    NoteUpdate update(Note note);
}
