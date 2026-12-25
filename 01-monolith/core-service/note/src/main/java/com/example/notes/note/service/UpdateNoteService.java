package com.example.notes.note.service;

import com.example.notes.note.model.value.NoteCreatorId;
import com.example.notes.note.model.value.NoteContent;
import com.example.notes.note.model.value.NoteId;
import com.example.notes.common.model.value.EntityVersion;

public interface UpdateNoteService {

    UpdateNoteOutcome update(NoteId id, EntityVersion seenVersion, NoteContent content, NoteCreatorId creatorId);
}
