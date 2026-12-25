package com.example.notes.note.port.in;

import com.example.notes.note.model.Note;
import com.example.notes.note.model.NoteContent;
import com.example.notes.user.model.UserId;

public interface CreateNoteUseCase {

    Note create(NoteContent content, UserId creatorId);
}
