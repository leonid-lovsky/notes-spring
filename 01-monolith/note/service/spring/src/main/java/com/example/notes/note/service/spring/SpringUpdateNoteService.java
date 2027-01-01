package com.example.notes.note.service.spring;

import com.example.notes.note.domain.NoteCreatorId;
import com.example.notes.note.domain.Note;
import com.example.notes.note.domain.NoteContent;
import com.example.notes.note.domain.NoteId;
import com.example.notes.note.service.ReadNoteService;
import com.example.notes.note.service.CreateNoteWithNewIdService;
import com.example.notes.note.service.UpdateNoteService;
import com.example.notes.note.storage.NoteUpdate;
import com.example.notes.note.storage.UpdateNoteStorage;
import com.example.notes.note.domain.NoteUpdatedAt;
import com.example.notes.note.domain.NoteVersion;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.InstantSource;
import java.util.Optional;

@Service
class SpringUpdateNoteService implements UpdateNoteService {

    private final ReadNoteService readNoteService;
    private final CreateNoteWithNewIdService createNoteWithNewIdService;
    private final UpdateNoteStorage updateNoteStorage;
    private final InstantSource instantSource;

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    SpringUpdateNoteService(ReadNoteService readNoteService, CreateNoteWithNewIdService createNoteWithNewIdService, UpdateNoteStorage updateNoteStorage, InstantSource instantSource) {
        this.readNoteService = readNoteService;
        this.createNoteWithNewIdService = createNoteWithNewIdService;
        this.updateNoteStorage = updateNoteStorage;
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
            Note separateNote = this.createNoteWithNewIdService.create(content, creatorId);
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
