package com.example.notes.note.service;

import com.example.notes.note.model.NoteCreatorId;
import com.example.notes.note.model.Note;
import com.example.notes.note.model.NoteContent;
import com.example.notes.note.model.NoteId;

public interface CreateNoteService {

    Note create(NoteId id, NoteContent content, NoteCreatorId creatorId);
}
