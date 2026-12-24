package com.example.notes.note;

import java.util.List;
import java.util.UUID;

public interface NoteStorage {

    void create(Note note);

    List<Note> findByCreatorUUID(UUID creatorUUID);
}
