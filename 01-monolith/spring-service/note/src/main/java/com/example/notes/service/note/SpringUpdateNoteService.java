package com.example.notes.service.note;

import com.example.notes.note.model.value.CreatorId;
import com.example.notes.note.model.Note;
import com.example.notes.note.model.value.NoteContent;
import com.example.notes.note.model.value.NoteId;
import com.example.notes.note.model.value.NoteUpdatedAt;
import com.example.notes.note.model.value.NoteVersion;
import com.example.notes.note.service.ReadNoteService;
import com.example.notes.note.service.UpdateNoteOutcome;
import com.example.notes.note.service.UpdateNoteService;
import com.example.notes.note.storage.NoteUpdate;
import com.example.notes.note.storage.UpdateNoteStorage;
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
    public UpdateNoteOutcome update(NoteId id, NoteVersion version, NoteContent content, CreatorId creatorId) {
        Optional<Note> found = this.readNoteService.readById(id, creatorId);
        if (found.isEmpty()) {
            return UpdateNoteOutcome.NOT_FOUND;
        }
        Note storedNote = found.get();
        if (!storedNote.version().equals(version)) {
            boolean sameContent = storedNote.content().equals(content);
            return sameContent ? UpdateNoteOutcome.UPDATED : UpdateNoteOutcome.OUTDATED;
        }
        Instant now = this.instantSource.instant();
        NoteUpdatedAt updatedAt = new NoteUpdatedAt(now);
        Note updatedNote = storedNote.withContent(content, updatedAt);
        NoteUpdate update = this.updateNoteStorage.update(updatedNote);
        // the note was changed after it was read above, so the newer one decides
        if (update == NoteUpdate.OUTDATED) {
            return this.update(id, version, content, creatorId);
        }
        return UpdateNoteOutcome.UPDATED;
    }
}
