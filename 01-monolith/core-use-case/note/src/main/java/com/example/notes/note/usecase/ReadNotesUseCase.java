package com.example.notes.note.usecase;

import com.example.notes.note.model.CreatorId;
import com.example.notes.note.model.Note;

import java.util.List;

public interface ReadNotesUseCase {

    List<Note> readByCreatorId(CreatorId creatorId);
}
