package com.example.notes.note;

import java.util.List;
import java.util.UUID;

public interface NoteService {

    Note create(NoteContent content, UUID creatorUUID);

    List<Note> findByCreatorUUID(UUID creatorUUID);
}
