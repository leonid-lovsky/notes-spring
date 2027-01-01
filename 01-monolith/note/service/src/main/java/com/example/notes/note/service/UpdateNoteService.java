package com.example.notes.note.service;

import com.example.notes.note.domain.NoteCreatorId;
import com.example.notes.note.domain.NoteContent;
import com.example.notes.note.domain.NoteId;
import com.example.notes.note.domain.NoteVersion;

public interface UpdateNoteService {

    UpdateNoteOutcome update(NoteId id, NoteVersion seenVersion, NoteContent content, NoteCreatorId creatorId);
}
