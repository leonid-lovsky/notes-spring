package com.example.notes.note.service;

import com.example.notes.note.model.values.NoteId;
import com.example.notes.common.model.entity.Entity;
import com.example.notes.note.model.values.NoteCreatorId;
import com.example.notes.note.model.entity.Note;

import java.util.List;

public interface ReadNotesService {

    List<Entity<Note, NoteId>> readByCreatorId(NoteCreatorId creatorId);
}
