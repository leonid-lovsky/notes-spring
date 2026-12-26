package com.example.notes.service.note;

import com.example.notes.common.model.entity.Entity;
import com.example.notes.note.model.values.NoteCreatorId;
import com.example.notes.note.model.entity.Note;
import com.example.notes.note.model.values.NoteContent;
import com.example.notes.note.model.values.NoteId;
import com.example.notes.note.service.CreateNoteService;
import com.example.notes.note.storage.CreateNoteStorage;
import com.example.notes.note.storage.NoteCreation;
import com.example.notes.note.storage.ReadNoteStorage;
import com.example.notes.common.model.values.EntityCreatedAt;
import org.springframework.stereotype.Service;
import org.springframework.util.IdGenerator;

import java.time.Instant;
import java.time.InstantSource;
import java.util.Optional;
import java.util.UUID;

@Service
public class SpringCreateNoteService implements CreateNoteService {

    private final CreateNoteStorage createNoteStorage;
    private final ReadNoteStorage readNoteStorage;
    private final IdGenerator idGenerator;
    private final InstantSource instantSource;

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    public SpringCreateNoteService(CreateNoteStorage createNoteStorage, ReadNoteStorage readNoteStorage, IdGenerator idGenerator, InstantSource instantSource) {
        this.createNoteStorage = createNoteStorage;
        this.readNoteStorage = readNoteStorage;
        this.idGenerator = idGenerator;
        this.instantSource = instantSource;
    }

    @Override
    public Entity<Note, NoteId> create(NoteId id, NoteContent content, NoteCreatorId creatorId) {
        Instant now = this.instantSource.instant();
        EntityCreatedAt createdAt = new EntityCreatedAt(now);
        Note attributes = new Note(content, creatorId);
        Entity<Note, NoteId> note = new Entity<>(id, attributes, createdAt);
        NoteCreation creation = this.createNoteStorage.create(note);
        if (creation == NoteCreation.CREATED) {
            return note;
        }
        Optional<Entity<Note, NoteId>> sentBefore = this.readNoteStorage.readById(id)
            .filter(storedNote -> storedNote.attributes().creatorId().equals(creatorId))
            .filter(storedNote -> storedNote.attributes().content().equals(content));
        if (sentBefore.isPresent()) {
            return sentBefore.get();
        }
        UUID otherUUID = this.idGenerator.generateId();
        NoteId otherId = new NoteId(otherUUID);
        return this.create(otherId, content, creatorId);
    }
}
