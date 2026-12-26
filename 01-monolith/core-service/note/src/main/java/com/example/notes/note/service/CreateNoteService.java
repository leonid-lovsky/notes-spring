package com.example.notes.note.service;

import com.example.notes.common.model.Entity;
import com.example.notes.note.model.NoteCreatorId;
import com.example.notes.note.model.Note;
import com.example.notes.note.model.NoteContent;
import com.example.notes.note.model.NoteId;

public interface CreateNoteService {

    Entity<Note, NoteId> create(NoteId id, NoteContent content, NoteCreatorId creatorId);
}
