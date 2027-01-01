package com.example.notes.note.service;

import com.example.notes.note.domain.NoteCreatorId;

public interface DeleteNotesService {

    void deleteByCreatorId(NoteCreatorId creatorId);
}
