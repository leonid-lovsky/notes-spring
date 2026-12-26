package com.example.notes.note.storage;

import com.example.notes.common.model.entity.Entity;
import com.example.notes.note.model.entity.Note;
import com.example.notes.note.model.values.NoteId;

import java.util.Optional;

public interface ReadNoteStorage {

    Optional<Entity<Note, NoteId>> readById(NoteId id);
}
