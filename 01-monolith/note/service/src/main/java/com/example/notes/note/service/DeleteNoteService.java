package com.example.notes.note.service;

import com.example.notes.note.domain.Note;
import com.example.notes.note.domain.NoteCreatorId;
import com.example.notes.note.domain.NoteId;

import java.util.Optional;

public interface DeleteNoteService {

    Optional<Note> delete(NoteId id, NoteCreatorId creatorId);
}
