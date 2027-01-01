package com.example.notes.note.service.spring;

import com.example.notes.note.domain.Note;
import com.example.notes.note.domain.NoteCreatorId;
import com.example.notes.note.domain.NoteId;
import com.example.notes.note.service.DeleteNoteService;
import com.example.notes.note.service.ReadNoteService;
import com.example.notes.note.storage.DeleteNoteStorage;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
class SpringDeleteNoteService implements DeleteNoteService {

    private final ReadNoteService readNoteService;
    private final DeleteNoteStorage deleteNoteStorage;

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    SpringDeleteNoteService(ReadNoteService readNoteService, DeleteNoteStorage deleteNoteStorage) {
        this.readNoteService = readNoteService;
        this.deleteNoteStorage = deleteNoteStorage;
    }

    @Override
    public Optional<Note> delete(NoteId id, NoteCreatorId creatorId) {
        Optional<Note> found = this.readNoteService.readById(id, creatorId);
        found.ifPresent(note -> this.deleteNoteStorage.delete(note.id()));
        return found;
    }
}
