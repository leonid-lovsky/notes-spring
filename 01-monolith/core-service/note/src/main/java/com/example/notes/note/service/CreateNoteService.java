package com.example.notes.note.service;

import com.example.notes.note.model.values.NoteCreatorId;
import com.example.notes.note.model.entity.Note;
import com.example.notes.note.model.values.NoteContent;
import com.example.notes.note.model.values.NoteId;

public interface CreateNoteService {

    Note create(NoteId id, NoteContent content, NoteCreatorId creatorId);
}
