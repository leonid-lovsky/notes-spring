package com.example.notes.note.service;

import com.example.notes.note.domain.Note;
import com.example.notes.note.domain.NoteContent;
import com.example.notes.note.domain.NoteCreatorId;

public interface CreateNoteWithNewIdService {

    Note create(NoteContent content, NoteCreatorId creatorId);
}
