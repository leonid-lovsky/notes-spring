package com.example.notes.note.service.spring;

import com.example.notes.note.domain.Note;
import com.example.notes.note.domain.NoteCreatorId;
import com.example.notes.note.domain.NoteId;
import com.example.notes.note.domain.NoteVersion;
import com.example.notes.note.storage.CreateNoteStorage;
import com.example.notes.note.storage.DeleteNoteStorage;
import com.example.notes.note.storage.DeleteNotesStorage;
import com.example.notes.note.storage.NoteCreation;
import com.example.notes.note.storage.NoteUpdate;
import com.example.notes.note.storage.ReadNoteStorage;
import com.example.notes.note.storage.ReadNotesStorage;
import com.example.notes.note.storage.UpdateNoteStorage;
import org.jspecify.annotations.NullMarked;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@NullMarked
class InMemoryNoteStorage implements CreateNoteStorage, DeleteNoteStorage, DeleteNotesStorage, ReadNoteStorage, ReadNotesStorage, UpdateNoteStorage {

    private final Map<NoteId, Note> notes = new HashMap<>();

    @Override
    public synchronized NoteCreation create(Note note) {
        Note storedNote = this.notes.putIfAbsent(note.id(), note);
        return storedNote == null ? NoteCreation.CREATED : NoteCreation.ID_TAKEN;
    }

    @Override
    public synchronized Optional<Note> readById(NoteId id) {
        Note storedNote = this.notes.get(id);
        return Optional.ofNullable(storedNote);
    }

    @Override
    public synchronized List<Note> readByCreatorId(NoteCreatorId creatorId) {
        return this.notes.values().stream()
            .filter(note -> note.creatorId().equals(creatorId))
            .toList();
    }

    @Override
    public synchronized NoteUpdate update(Note note) {
        Note storedNote = this.notes.get(note.id());
        if (storedNote == null || !storedNote.version().equals(note.version())) {
            return NoteUpdate.OUTDATED;
        }
        NoteVersion nextVersion = new NoteVersion(note.version().value() + 1);
        Note updatedNote = new Note(note.id(), note.content(), note.creatorId(), nextVersion, note.createdAt(), note.updatedAt());
        this.notes.put(note.id(), updatedNote);
        return NoteUpdate.UPDATED;
    }

    @Override
    public synchronized void delete(NoteId id) {
        this.notes.remove(id);
    }

    @Override
    public synchronized void deleteByCreatorId(NoteCreatorId creatorId) {
        this.notes.values().removeIf(note -> note.creatorId().equals(creatorId));
    }
}
