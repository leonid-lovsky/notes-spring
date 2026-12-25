package com.example.notes.note.storage;

import com.example.notes.note.model.value.CreatorId;
import com.example.notes.note.model.Note;

import java.util.List;

public interface ReadNotesStorage {

    List<Note> readByCreatorId(CreatorId creatorId);
}
