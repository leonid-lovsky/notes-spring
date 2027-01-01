package com.example.notes.note.service.spring;

import com.example.notes.note.domain.NoteCreatorId;
import com.example.notes.note.domain.Note;
import com.example.notes.note.domain.NoteContent;
import com.example.notes.note.domain.NoteId;
import com.example.notes.note.service.ReadNoteService;
import com.example.notes.note.service.CreateNoteService;
import com.example.notes.note.service.UpdateNoteService;
import com.example.notes.note.storage.NoteUpdate;
import com.example.notes.note.storage.UpdateNoteStorage;
import com.example.notes.note.domain.NoteUpdatedAt;
import com.example.notes.note.domain.NoteVersion;
import org.springframework.stereotype.Service;
import org.springframework.util.IdGenerator;

import java.time.Instant;
import java.time.InstantSource;
import java.util.Optional;
import java.util.UUID;

@Service
class SpringUpdateNoteService implements UpdateNoteService {

    private final ReadNoteService readNoteService;
    private final CreateNoteService createNoteService;
    private final UpdateNoteStorage updateNoteStorage;
    private final IdGenerator idGenerator;
    private final InstantSource instantSource;

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    SpringUpdateNoteService(ReadNoteService readNoteService, CreateNoteService createNoteService, UpdateNoteStorage updateNoteStorage, IdGenerator idGenerator, InstantSource instantSource) {
        this.readNoteService = readNoteService;
        this.createNoteService = createNoteService;
        this.updateNoteStorage = updateNoteStorage;
        this.idGenerator = idGenerator;
        this.instantSource = instantSource;
    }

    @Override
    public Optional<Note> update(NoteId id, NoteVersion seenVersion, NoteContent content, NoteCreatorId creatorId) {
        Optional<Note> found = this.readNoteService.readById(id, creatorId);
        if (found.isEmpty()) {
            return found;
        }
        Note storedNote = found.get();
        boolean outdated = !storedNote.version().equals(seenVersion);
        if (outdated && storedNote.content().equals(content)) {
            return found;
        }
        if (outdated) {
            UUID separateNoteUUID = this.idGenerator.generateId();
            NoteId separateNoteId = new NoteId(separateNoteUUID);
            Note separateNote = this.createNoteService.create(separateNoteId, content, creatorId);
            return Optional.of(separateNote);
        }
        Instant now = this.instantSource.instant();
        NoteUpdatedAt updatedAt = new NoteUpdatedAt(now);
        Note updatedNote = storedNote.withContent(content, updatedAt);
        NoteUpdate update = this.updateNoteStorage.update(updatedNote);
        if (update == NoteUpdate.OUTDATED) {
            return this.update(id, seenVersion, content, creatorId);
        }
        return this.readNoteService.readById(id, creatorId);
    }
}
