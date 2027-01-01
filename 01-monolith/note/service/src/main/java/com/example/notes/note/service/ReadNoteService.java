package com.example.notes.note.service;

import com.example.notes.note.domain.NoteCreatorId;
import com.example.notes.note.domain.Note;
import com.example.notes.note.domain.NoteId;

import java.util.Optional;

public interface ReadNoteService {

    Optional<Note> readById(NoteId id, NoteCreatorId creatorId);
}
