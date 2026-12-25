package com.example.notes.note.service;

import com.example.notes.note.model.value.CreatorId;
import com.example.notes.note.model.Note;
import com.example.notes.note.model.value.NoteContent;
import com.example.notes.note.model.value.NoteId;

public interface CreateNoteService {

    // the same text sent again with the same identifier is the same note, another text becomes a note of its own
    Note create(NoteId id, NoteContent content, CreatorId creatorId);
}
