package com.example.notes.note.service;

import com.example.notes.note.model.NoteCreatorId;
import com.example.notes.note.model.NoteContent;
import com.example.notes.note.model.NoteId;
import com.example.notes.note.model.NoteVersion;

public interface UpdateNoteService {

    UpdateNoteOutcome update(NoteId id, NoteVersion seenVersion, NoteContent content, NoteCreatorId creatorId);
}
