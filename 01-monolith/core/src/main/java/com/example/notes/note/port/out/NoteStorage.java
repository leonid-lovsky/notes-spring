package com.example.notes.note.port.out;

import com.example.notes.note.model.Note;
import com.example.notes.user.model.UserId;

import java.util.List;

public interface NoteStorage {

    void create(Note note);

    List<Note> findByCreatorId(UserId creatorId);
}
