package com.example.notes.note.storage;

import com.example.notes.note.domain.NoteId;

public interface DeleteNoteStorage {

    void delete(NoteId id);
}
