package com.example.notes.note.service;

import com.example.notes.note.model.value.CreatorId;
import com.example.notes.note.model.Note;

import java.util.List;

public interface ReadNotesService {

    List<Note> readByCreatorId(CreatorId creatorId);
}
