package com.example.notes.note.storage;

import com.example.notes.common.model.Entity;
import com.example.notes.note.model.Note;
import com.example.notes.note.model.NoteId;

import java.util.Optional;

public interface ReadNoteStorage {

    Optional<Entity<Note, NoteId>> readById(NoteId id);
}
