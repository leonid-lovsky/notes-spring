package com.example.notes.note.service;

import com.example.notes.note.model.NoteCreatorId;
import com.example.notes.note.model.Note;
import com.example.notes.note.model.NoteId;

import java.util.Optional;

public interface ReadNoteService {

    Optional<Note> readById(NoteId id, NoteCreatorId creatorId);
}
