package com.example.notes.service;

import com.example.notes.model.Note;
import com.example.notes.model.User;

import java.util.List;
import java.util.UUID;

public interface NoteService {

    Note create(String content, User owner);

    List<Note> findByOwnerUUID(UUID ownerUUID);
}
