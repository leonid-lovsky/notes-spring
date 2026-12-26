package com.example.notes.service.note;

import com.example.notes.common.model.entity.Entity;
import com.example.notes.note.model.values.NoteCreatorId;
import com.example.notes.note.model.entity.Note;
import com.example.notes.note.model.values.NoteId;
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
    public Optional<Entity<Note, NoteId>> readById(NoteId id, NoteCreatorId creatorId) {
        return this.readNoteStorage.readById(id)
            .filter(note -> note.attributes().creatorId().equals(creatorId));
    }
}
