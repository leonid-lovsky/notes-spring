package com.example.notes.note.storage;

import com.example.notes.note.model.NoteId;
import com.example.notes.common.model.Entity;
import com.example.notes.note.model.Note;

public interface UpdateNoteStorage {

    NoteUpdate update(Entity<Note, NoteId> note);
}
