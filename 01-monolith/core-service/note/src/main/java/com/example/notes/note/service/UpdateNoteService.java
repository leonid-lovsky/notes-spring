package com.example.notes.note.service;

import com.example.notes.note.model.CreatorId;
import com.example.notes.note.model.NoteContent;
import com.example.notes.note.model.NoteId;

public interface UpdateNoteService {

    // the version is the one that the user has seen, and a note changed since then stays as it is
    UpdateNoteOutcome update(NoteId id, long version, NoteContent content, CreatorId creatorId);
}
