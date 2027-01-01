package com.example.notes.note.service;

import com.example.notes.note.domain.NoteCreatorId;
import com.example.notes.note.domain.Note;
import com.example.notes.note.domain.NoteContent;
import com.example.notes.note.domain.NoteId;

public interface CreateNoteService {

    Note create(NoteId id, NoteContent content, NoteCreatorId creatorId);
}
