package com.example.notes.service;

import com.example.notes.note.model.Note;
import com.example.notes.note.model.NoteContent;
import com.example.notes.note.model.NoteId;
import com.example.notes.note.port.in.CreateNoteUseCase;
import com.example.notes.note.port.out.NoteStorage;
import com.example.notes.record.CurrentTime;
import com.example.notes.user.model.UserId;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class CreateNoteService implements CreateNoteUseCase {

    private final NoteStorage noteStorage;

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    public CreateNoteService(NoteStorage noteStorage) {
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
}
