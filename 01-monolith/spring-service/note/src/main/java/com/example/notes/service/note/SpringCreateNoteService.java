package com.example.notes.service.note;

import com.example.notes.note.model.CreatorId;
import com.example.notes.note.model.Note;
import com.example.notes.note.model.NoteContent;
import com.example.notes.note.model.NoteId;
import com.example.notes.note.service.CreateNoteService;
import com.example.notes.note.storage.CreateNoteStorage;
import com.example.notes.note.storage.NoteCreation;
import com.example.notes.note.storage.ReadNoteStorage;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Optional;

@Service
public class SpringCreateNoteService implements CreateNoteService {

    private final CreateNoteStorage createNoteStorage;
    private final ReadNoteStorage readNoteStorage;

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    public SpringCreateNoteService(CreateNoteStorage createNoteStorage, ReadNoteStorage readNoteStorage) {
        this.createNoteStorage = createNoteStorage;
        this.readNoteStorage = readNoteStorage;
    }

    @Override
    public Note create(NoteId id, NoteContent content, CreatorId creatorId) {
        Instant createdAt = CurrentTime.now();
        Note note = new Note(id, createdAt, content, creatorId);
        NoteCreation creation = this.createNoteStorage.create(note);
        if (creation == NoteCreation.CREATED) {
            return note;
        }
        Optional<Note> sentBefore = this.readNoteStorage.readById(id)
            .filter(storedNote -> storedNote.getCreatorId().equals(creatorId))
            .filter(storedNote -> storedNote.getContent().equals(content));
        if (sentBefore.isPresent()) {
            return sentBefore.get();
        }
        NoteId otherId = NoteId.random();
        return this.create(otherId, content, creatorId);
    }
}
