package com.example.notes.note.storage;

import com.example.notes.note.domain.NoteCreatorId;
import com.example.notes.note.domain.Note;

import java.util.List;

public interface ReadNotesStorage {

    List<Note> readByCreatorId(NoteCreatorId creatorId);
}
