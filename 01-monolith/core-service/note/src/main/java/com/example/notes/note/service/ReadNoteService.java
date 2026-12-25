package com.example.notes.note.service;

import com.example.notes.note.model.value.CreatorId;
import com.example.notes.note.model.Note;
import com.example.notes.note.model.value.NoteId;

import java.util.Optional;

public interface ReadNoteService {

    // a note of another user is answered like one that does not exist, so that nothing is told about it
    Optional<Note> readById(NoteId id, CreatorId creatorId);
}
