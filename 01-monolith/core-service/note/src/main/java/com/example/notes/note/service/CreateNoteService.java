package com.example.notes.note.service;

import com.example.notes.note.model.CreatorId;
import com.example.notes.note.model.Note;
import com.example.notes.note.model.NoteContent;
import com.example.notes.note.model.NoteId;

public interface CreateNoteService {

    // the same text sent again with the same identifier is the same note, another text becomes a note of its own
    Note create(NoteId id, NoteContent content, CreatorId creatorId);
}
