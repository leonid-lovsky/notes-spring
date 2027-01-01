package com.example.notes.note.service.spring;

import com.example.notes.note.domain.Note;
import com.example.notes.note.domain.NoteContent;
import com.example.notes.note.domain.NoteCreatorId;
import com.example.notes.note.domain.NoteId;
import com.example.notes.note.service.CreateNoteService;
import com.example.notes.note.service.CreateNoteWithNewIdService;
import org.springframework.stereotype.Service;
import org.springframework.util.IdGenerator;

import java.util.UUID;

@Service
class SpringCreateNoteWithNewIdService implements CreateNoteWithNewIdService {

    private final CreateNoteService createNoteService;
    private final IdGenerator idGenerator;

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    SpringCreateNoteWithNewIdService(CreateNoteService createNoteService, IdGenerator idGenerator) {
        this.createNoteService = createNoteService;
        this.idGenerator = idGenerator;
    }

    @Override
    public Note create(NoteContent content, NoteCreatorId creatorId) {
        UUID noteUUID = this.idGenerator.generateId();
        NoteId noteId = new NoteId(noteUUID);
        return this.createNoteService.create(noteId, content, creatorId);
    }
}
