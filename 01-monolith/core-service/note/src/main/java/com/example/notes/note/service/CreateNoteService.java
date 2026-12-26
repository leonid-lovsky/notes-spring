package com.example.notes.note.service;

import com.example.notes.common.model.entity.Entity;
import com.example.notes.note.model.values.NoteCreatorId;
import com.example.notes.note.model.entity.Note;
import com.example.notes.note.model.values.NoteContent;
import com.example.notes.note.model.values.NoteId;

public interface CreateNoteService {

    Entity<Note, NoteId> create(NoteId id, NoteContent content, NoteCreatorId creatorId);
}
