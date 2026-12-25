package com.example.notes.note.service;

import com.example.notes.note.model.CreatorId;
import com.example.notes.note.model.Note;
import com.example.notes.note.usecase.ReadNotesUseCase;
import com.example.notes.note.storage.ReadNotesPort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ReadNotesService implements ReadNotesUseCase {

    private final ReadNotesPort readNotesPort;

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    public ReadNotesService(ReadNotesPort readNotesPort) {
        this.readNotesPort = readNotesPort;
    }

    @Override
    public List<Note> readByCreatorId(CreatorId creatorId) {
        return this.readNotesPort.readByCreatorId(creatorId);
    }
}
