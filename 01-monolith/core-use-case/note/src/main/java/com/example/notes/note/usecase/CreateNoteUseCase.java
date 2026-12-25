package com.example.notes.note.usecase;

import com.example.notes.note.model.CreatorId;
import com.example.notes.note.model.Note;
import com.example.notes.note.model.NoteContent;

public interface CreateNoteUseCase {

    Note create(NoteContent content, CreatorId creatorId);
}
