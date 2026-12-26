package com.example.notes.note.storage;

import com.example.notes.note.model.values.NoteId;
import com.example.notes.common.model.entity.Entity;
import com.example.notes.note.model.entity.Note;

public interface UpdateNoteStorage {

    NoteUpdate update(Entity<Note, NoteId> note);
}
