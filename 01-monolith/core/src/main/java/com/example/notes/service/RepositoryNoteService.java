package com.example.notes.service;

import com.example.notes.model.Note;
import com.example.notes.storage.NoteStorage;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class RepositoryNoteService implements NoteService {

    private final NoteStorage noteStorage;

    public RepositoryNoteService(NoteStorage noteStorage) {
        this.noteStorage = noteStorage;
    }

    @Override
    public Note create(String content, UUID creatorUUID) {
        UUID noteUUID = UUID.randomUUID();
        Instant createdAt = CurrentTime.now();
        Note note = new Note(noteUUID, createdAt, content, creatorUUID);
        this.noteStorage.create(note);
        return note;
    }

    @Override
    public List<Note> findByCreatorUUID(UUID creatorUUID) {
        return this.noteStorage.findByCreatorUUID(creatorUUID);
    }
}
