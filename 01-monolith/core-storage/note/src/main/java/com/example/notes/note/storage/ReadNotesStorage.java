package com.example.notes.note.storage;

import com.example.notes.note.model.NoteCreatorId;
import com.example.notes.note.model.Note;

import java.util.List;

public interface ReadNotesStorage {

    List<Note> readByCreatorId(NoteCreatorId creatorId);
}
