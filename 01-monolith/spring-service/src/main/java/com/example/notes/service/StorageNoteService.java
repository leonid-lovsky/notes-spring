package com.example.notes.service;

import com.example.notes.note.Note;
import com.example.notes.note.NoteContent;
import com.example.notes.note.NoteId;
import com.example.notes.note.NoteService;
import com.example.notes.note.NoteStorage;
import com.example.notes.record.CurrentTime;
import com.example.notes.user.UserId;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class StorageNoteService implements NoteService {

    private final NoteStorage noteStorage;

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    public StorageNoteService(NoteStorage noteStorage) {
        this.noteStorage = noteStorage;
    }

    @Override
    public Note create(NoteContent content, UserId creatorId) {
        NoteId noteId = NoteId.random();
        Instant createdAt = CurrentTime.now();
        Note note = new Note(noteId, createdAt, content, creatorId);
        this.noteStorage.create(note);
        return note;
    }

    @Override
    public List<Note> findByCreatorId(UserId creatorId) {
        return this.noteStorage.findByCreatorId(creatorId);
    }
}
