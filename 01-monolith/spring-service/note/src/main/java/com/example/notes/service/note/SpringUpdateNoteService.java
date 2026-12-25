package com.example.notes.service.note;

import com.example.notes.note.model.CreatorId;
import com.example.notes.note.model.Note;
import com.example.notes.note.model.NoteContent;
import com.example.notes.note.model.NoteId;
import com.example.notes.note.service.ReadNoteService;
import com.example.notes.note.service.UpdateNoteOutcome;
import com.example.notes.note.service.UpdateNoteService;
import com.example.notes.note.storage.NoteUpdate;
import com.example.notes.note.storage.UpdateNoteStorage;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Optional;

@Service
public class SpringUpdateNoteService implements UpdateNoteService {

    private final ReadNoteService readNoteService;
    private final UpdateNoteStorage updateNoteStorage;

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    public SpringUpdateNoteService(ReadNoteService readNoteService, UpdateNoteStorage updateNoteStorage) {
        this.readNoteService = readNoteService;
        this.updateNoteStorage = updateNoteStorage;
    }

    @Override
    public UpdateNoteOutcome update(NoteId id, long version, NoteContent content, CreatorId creatorId) {
        Optional<Note> found = this.readNoteService.readById(id, creatorId);
        if (found.isEmpty()) {
            return UpdateNoteOutcome.NOT_FOUND;
        }
        Note storedNote = found.get();
        if (storedNote.getVersion() != version) {
            boolean sameContent = storedNote.getContent().equals(content);
            return sameContent ? UpdateNoteOutcome.UPDATED : UpdateNoteOutcome.OUTDATED;
        }
        Instant updatedAt = CurrentTime.now();
        Note updatedNote = storedNote.withContent(content, updatedAt);
        NoteUpdate update = this.updateNoteStorage.update(updatedNote);
        // the note was changed after it was read above, so the newer one decides
        if (update == NoteUpdate.OUTDATED) {
            return this.update(id, version, content, creatorId);
        }
        return UpdateNoteOutcome.UPDATED;
    }
}
