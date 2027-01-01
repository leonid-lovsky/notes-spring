package com.example.notes.note.service;

import com.example.notes.note.model.NoteCreatorId;
import com.example.notes.note.model.Note;

import java.util.List;

public interface ReadNotesService {

    List<Note> readByCreatorId(NoteCreatorId creatorId);
}
