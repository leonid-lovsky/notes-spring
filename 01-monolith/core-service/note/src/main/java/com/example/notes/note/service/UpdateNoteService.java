package com.example.notes.note.service;

import com.example.notes.note.model.values.NoteCreatorId;
import com.example.notes.note.model.values.NoteContent;
import com.example.notes.note.model.values.NoteId;
import com.example.notes.common.model.values.EntityVersion;

public interface UpdateNoteService {

    UpdateNoteOutcome update(NoteId id, EntityVersion seenVersion, NoteContent content, NoteCreatorId creatorId);
}
