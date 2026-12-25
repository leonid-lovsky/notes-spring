package com.example.notes.note.storage;

import com.example.notes.note.model.values.NoteCreatorId;
import com.example.notes.note.model.entity.Note;

import java.util.List;

public interface ReadNotesStorage {

    List<Note> readByCreatorId(NoteCreatorId creatorId);
}
