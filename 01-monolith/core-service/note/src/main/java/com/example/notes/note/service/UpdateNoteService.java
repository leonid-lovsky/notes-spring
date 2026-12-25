package com.example.notes.note.service;

import com.example.notes.note.model.value.CreatorId;
import com.example.notes.note.model.value.NoteContent;
import com.example.notes.note.model.value.NoteId;
import com.example.notes.note.model.value.NoteVersion;

public interface UpdateNoteService {

    UpdateNoteOutcome update(NoteId id, NoteVersion seenVersion, NoteContent content, CreatorId creatorId);
}
