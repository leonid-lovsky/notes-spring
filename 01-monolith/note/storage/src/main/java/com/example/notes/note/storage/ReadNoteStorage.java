package com.example.notes.note.storage;

import com.example.notes.note.domain.Note;
import com.example.notes.note.domain.NoteId;

import java.util.Optional;

public interface ReadNoteStorage {

    Optional<Note> readById(NoteId id);
}
