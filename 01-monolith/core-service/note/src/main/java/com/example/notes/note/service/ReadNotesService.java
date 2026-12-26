package com.example.notes.note.service;

import com.example.notes.note.model.NoteId;
import com.example.notes.common.model.Entity;
import com.example.notes.note.model.NoteCreatorId;
import com.example.notes.note.model.Note;

import java.util.List;

public interface ReadNotesService {

    List<Entity<Note, NoteId>> readByCreatorId(NoteCreatorId creatorId);
}
