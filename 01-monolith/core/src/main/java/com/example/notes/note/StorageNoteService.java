package com.example.notes.note;

import com.example.notes.record.CurrentTime;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class StorageNoteService implements NoteService {

    private final NoteStorage noteStorage;

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    public StorageNoteService(NoteStorage noteStorage) {
        this.noteStorage = noteStorage;
    }

    @Override
    public Note create(NoteContent content, UUID creatorUUID) {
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
