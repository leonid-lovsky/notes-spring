package com.example.notes.note.storage;

import com.example.notes.note.model.Note;
import com.example.notes.note.model.value.NoteId;

import java.util.Optional;

public interface ReadNoteStorage {

    Optional<Note> readById(NoteId id);
}
