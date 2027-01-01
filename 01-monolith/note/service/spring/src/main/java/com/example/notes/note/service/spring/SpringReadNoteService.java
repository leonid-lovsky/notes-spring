package com.example.notes.note.service.spring;

import com.example.notes.note.domain.NoteCreatorId;
import com.example.notes.note.domain.Note;
import com.example.notes.note.domain.NoteId;
import com.example.notes.note.service.ReadNoteService;
import com.example.notes.note.storage.ReadNoteStorage;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class SpringReadNoteService implements ReadNoteService {

    private final ReadNoteStorage readNoteStorage;

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    public SpringReadNoteService(ReadNoteStorage readNoteStorage) {
        this.readNoteStorage = readNoteStorage;
    }

    @Override
    public Optional<Note> readById(NoteId id, NoteCreatorId creatorId) {
        return this.readNoteStorage.readById(id)
            .filter(note -> note.creatorId().equals(creatorId));
    }
}
