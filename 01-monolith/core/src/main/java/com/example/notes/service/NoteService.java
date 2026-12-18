package com.example.notes.service;

import com.example.notes.model.Note;

import java.util.List;
import java.util.UUID;

public interface NoteService {

    Note create(String content, UUID creatorUUID);

    List<Note> findByCreatorUUID(UUID creatorUUID);
}
