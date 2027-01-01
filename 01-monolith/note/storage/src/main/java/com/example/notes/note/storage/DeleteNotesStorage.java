package com.example.notes.note.storage;

import com.example.notes.note.domain.NoteCreatorId;

public interface DeleteNotesStorage {

    void deleteByCreatorId(NoteCreatorId creatorId);
}
