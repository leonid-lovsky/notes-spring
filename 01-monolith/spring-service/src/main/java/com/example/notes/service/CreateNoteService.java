package com.example.notes.service;

import com.example.notes.note.model.CreatorId;
import com.example.notes.note.model.Note;
import com.example.notes.note.model.NoteContent;
import com.example.notes.note.model.NoteId;
import com.example.notes.note.port.in.CreateNoteUseCase;
import com.example.notes.note.port.out.CreateNotePort;
import com.example.notes.record.CurrentTime;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class CreateNoteService implements CreateNoteUseCase {

    private final CreateNotePort createNotePort;

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    public CreateNoteService(CreateNotePort createNotePort) {
        this.createNotePort = createNotePort;
    }

    @Override
    public Note create(NoteContent content, CreatorId creatorId) {
        NoteId noteId = NoteId.random();
        Instant createdAt = CurrentTime.now();
        Note note = new Note(noteId, createdAt, content, creatorId);
        this.createNotePort.create(note);
        return note;
    }
}
