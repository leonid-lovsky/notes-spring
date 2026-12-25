package com.example.notes.note.port.out;

import com.example.notes.note.model.CreatorId;
import com.example.notes.note.model.Note;

import java.util.List;

public interface ReadNotesPort {

    List<Note> readByCreatorId(CreatorId creatorId);
}
