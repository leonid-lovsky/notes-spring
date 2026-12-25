package com.example.notes.service;

import com.example.notes.note.model.Note;
import com.example.notes.note.port.in.FindNotesUseCase;
import com.example.notes.note.port.out.NoteStorage;
import com.example.notes.user.model.UserId;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FindNotesService implements FindNotesUseCase {

    private final NoteStorage noteStorage;

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    public FindNotesService(NoteStorage noteStorage) {
        this.noteStorage = noteStorage;
    }

    @Override
    public List<Note> findByCreatorId(UserId creatorId) {
        return this.noteStorage.findByCreatorId(creatorId);
    }
}
