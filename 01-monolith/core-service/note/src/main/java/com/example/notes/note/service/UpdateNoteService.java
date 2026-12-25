package com.example.notes.note.service;

import com.example.notes.note.model.CreatorId;
import com.example.notes.note.model.NoteContent;
import com.example.notes.note.model.NoteId;

public interface UpdateNoteService {

    // the version is the one that the user has seen, and a note changed since then stays as it is;
    // if it has the same text already, there is nothing left to save, and the note counts as updated
    UpdateNoteOutcome update(NoteId id, long version, NoteContent content, CreatorId creatorId);
}
