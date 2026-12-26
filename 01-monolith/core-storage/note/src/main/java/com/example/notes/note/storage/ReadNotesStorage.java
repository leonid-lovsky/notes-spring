package com.example.notes.note.storage;

import com.example.notes.note.model.NoteId;
import com.example.notes.common.model.Entity;
import com.example.notes.note.model.NoteCreatorId;
import com.example.notes.note.model.Note;

import java.util.List;

public interface ReadNotesStorage {

    List<Entity<Note, NoteId>> readByCreatorId(NoteCreatorId creatorId);
}
