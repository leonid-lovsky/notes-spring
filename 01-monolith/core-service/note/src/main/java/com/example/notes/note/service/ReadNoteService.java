package com.example.notes.note.service;

import com.example.notes.note.model.values.NoteCreatorId;
import com.example.notes.note.model.entity.Note;
import com.example.notes.note.model.values.NoteId;

import java.util.Optional;

public interface ReadNoteService {

    Optional<Note> readById(NoteId id, NoteCreatorId creatorId);
}
