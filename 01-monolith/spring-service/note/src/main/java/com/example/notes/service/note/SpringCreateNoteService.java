package com.example.notes.service.note;

import com.example.notes.note.model.CreatorId;
import com.example.notes.note.model.Note;
import com.example.notes.note.model.NoteContent;
import com.example.notes.note.model.NoteId;
import com.example.notes.note.service.CreateNoteService;
import com.example.notes.note.storage.CreateNoteStorage;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class SpringCreateNoteService implements CreateNoteService {

    private final CreateNoteStorage createNoteStorage;

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    public SpringCreateNoteService(CreateNoteStorage createNoteStorage) {
        this.createNoteStorage = createNoteStorage;
    }

    @Override
    public Note create(NoteContent content, CreatorId creatorId) {
        NoteId noteId = NoteId.random();
        Instant createdAt = CurrentTime.now();
        Note note = new Note(noteId, createdAt, content, creatorId);
        this.createNoteStorage.create(note);
        return note;
    }
}
