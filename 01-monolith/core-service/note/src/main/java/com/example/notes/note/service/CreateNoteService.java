package com.example.notes.note.service;

import com.example.notes.note.model.CreatorId;
import com.example.notes.note.model.Note;
import com.example.notes.note.model.NoteContent;

public interface CreateNoteService {

    Note create(NoteContent content, CreatorId creatorId);
}
