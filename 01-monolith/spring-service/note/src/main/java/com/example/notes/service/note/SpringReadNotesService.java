package com.example.notes.service.note;

import com.example.notes.note.model.values.NoteId;
import com.example.notes.common.model.entity.Entity;
import com.example.notes.note.model.values.NoteCreatorId;
import com.example.notes.note.model.entity.Note;
import com.example.notes.note.service.ReadNotesService;
import com.example.notes.note.storage.ReadNotesStorage;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SpringReadNotesService implements ReadNotesService {

    private final ReadNotesStorage readNotesStorage;

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    public SpringReadNotesService(ReadNotesStorage readNotesStorage) {
        this.readNotesStorage = readNotesStorage;
    }

    @Override
    public List<Entity<Note, NoteId>> readByCreatorId(NoteCreatorId creatorId) {
        return this.readNotesStorage.readByCreatorId(creatorId);
    }
}
