package com.example.notes.note.service;

import com.example.notes.note.model.value.CreatorId;
import com.example.notes.note.model.entity.Note;
import com.example.notes.note.model.value.NoteContent;
import com.example.notes.note.model.value.NoteId;

public interface CreateNoteService {

    Note create(NoteId id, NoteContent content, CreatorId creatorId);
}
