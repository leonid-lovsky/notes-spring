package com.example.notes.note.service;

import com.example.notes.common.model.Entity;
import com.example.notes.note.model.NoteCreatorId;
import com.example.notes.note.model.Note;
import com.example.notes.note.model.NoteId;

import java.util.Optional;

public interface ReadNoteService {

    Optional<Entity<Note, NoteId>> readById(NoteId id, NoteCreatorId creatorId);
}
