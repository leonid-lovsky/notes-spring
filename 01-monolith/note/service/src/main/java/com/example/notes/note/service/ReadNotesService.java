package com.example.notes.note.service;

import com.example.notes.note.domain.NoteCreatorId;
import com.example.notes.note.domain.Note;

import java.util.List;

public interface ReadNotesService {

    List<Note> readByCreatorId(NoteCreatorId creatorId);
}
