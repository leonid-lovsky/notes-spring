package com.example.notes.note.storage;

import com.example.notes.note.model.Note;

public interface UpdateNoteStorage {

    // replaces the stored note only while it has the version of the given one, so a missing note is outdated as well
    NoteUpdate update(Note note);
}
