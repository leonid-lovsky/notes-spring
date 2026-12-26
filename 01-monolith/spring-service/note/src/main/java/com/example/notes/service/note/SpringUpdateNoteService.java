package com.example.notes.service.note;

import com.example.notes.common.model.entity.Entity;
import com.example.notes.note.model.values.NoteCreatorId;
import com.example.notes.note.model.entity.Note;
import com.example.notes.note.model.values.NoteContent;
import com.example.notes.note.model.values.NoteId;
import com.example.notes.note.service.ReadNoteService;
import com.example.notes.note.service.UpdateNoteOutcome;
import com.example.notes.note.service.UpdateNoteService;
import com.example.notes.note.storage.NoteUpdate;
import com.example.notes.note.storage.UpdateNoteStorage;
import com.example.notes.common.model.values.EntityUpdatedAt;
import com.example.notes.common.model.values.EntityVersion;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.InstantSource;
import java.util.Optional;

@Service
public class SpringUpdateNoteService implements UpdateNoteService {

    private final ReadNoteService readNoteService;
    private final UpdateNoteStorage updateNoteStorage;
    private final InstantSource instantSource;

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    public SpringUpdateNoteService(ReadNoteService readNoteService, UpdateNoteStorage updateNoteStorage, InstantSource instantSource) {
        this.readNoteService = readNoteService;
        this.updateNoteStorage = updateNoteStorage;
        this.instantSource = instantSource;
    }

    @Override
    public UpdateNoteOutcome update(NoteId id, EntityVersion seenVersion, NoteContent content, NoteCreatorId creatorId) {
        Optional<Entity<Note, NoteId>> found = this.readNoteService.readById(id, creatorId);
        if (found.isEmpty()) {
            return UpdateNoteOutcome.NOT_FOUND;
        }
        Entity<Note, NoteId> storedNote = found.get();
        if (!storedNote.version().equals(seenVersion)) {
            boolean sameContent = storedNote.attributes().content().equals(content);
            return sameContent ? UpdateNoteOutcome.UPDATED : UpdateNoteOutcome.OUTDATED;
        }
        Instant now = this.instantSource.instant();
        EntityUpdatedAt updatedAt = new EntityUpdatedAt(now);
        Note updatedAttributes = storedNote.attributes().withContent(content);
        Entity<Note, NoteId> updatedNote = storedNote.with(updatedAttributes, updatedAt);
        NoteUpdate update = this.updateNoteStorage.update(updatedNote);
        boolean changedMeanwhile = update == NoteUpdate.OUTDATED;
        if (changedMeanwhile) {
            return this.update(id, seenVersion, content, creatorId);
        }
        return UpdateNoteOutcome.UPDATED;
    }
}
