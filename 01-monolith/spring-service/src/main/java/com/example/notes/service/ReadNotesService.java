package com.example.notes.service;

import com.example.notes.note.model.Note;
import com.example.notes.note.port.in.ReadNotesUseCase;
import com.example.notes.note.port.out.NoteStorage;
import com.example.notes.user.model.UserId;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ReadNotesService implements ReadNotesUseCase {

    private final NoteStorage noteStorage;

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    public ReadNotesService(NoteStorage noteStorage) {
        this.noteStorage = noteStorage;
    }

    @Override
    public List<Note> readByCreatorId(UserId creatorId) {
        return this.noteStorage.readByCreatorId(creatorId);
    }
}
