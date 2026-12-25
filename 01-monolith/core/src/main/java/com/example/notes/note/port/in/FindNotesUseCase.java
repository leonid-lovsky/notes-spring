package com.example.notes.note.port.in;

import com.example.notes.note.model.Note;
import com.example.notes.user.model.UserId;

import java.util.List;

public interface FindNotesUseCase {

    List<Note> findByCreatorId(UserId creatorId);
}
