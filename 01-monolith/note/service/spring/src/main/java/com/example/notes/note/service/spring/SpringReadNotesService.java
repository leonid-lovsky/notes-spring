package com.example.notes.note.service.spring;

import com.example.notes.note.domain.NoteCreatorId;
import com.example.notes.note.domain.Note;
import com.example.notes.note.service.ReadNotesService;
import com.example.notes.note.storage.ReadNotesStorage;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
class SpringReadNotesService implements ReadNotesService {

    private final ReadNotesStorage readNotesStorage;

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    SpringReadNotesService(ReadNotesStorage readNotesStorage) {
        this.readNotesStorage = readNotesStorage;
    }

    @Override
    public List<Note> readByCreatorId(NoteCreatorId creatorId) {
        return this.readNotesStorage.readByCreatorId(creatorId);
    }
}
