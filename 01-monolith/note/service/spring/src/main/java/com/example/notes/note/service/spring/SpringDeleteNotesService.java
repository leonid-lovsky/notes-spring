package com.example.notes.note.service.spring;

import com.example.notes.note.domain.NoteCreatorId;
import com.example.notes.note.service.DeleteNotesService;
import com.example.notes.note.storage.DeleteNotesStorage;
import org.springframework.stereotype.Service;

@Service
class SpringDeleteNotesService implements DeleteNotesService {

    private final DeleteNotesStorage deleteNotesStorage;

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    SpringDeleteNotesService(DeleteNotesStorage deleteNotesStorage) {
        this.deleteNotesStorage = deleteNotesStorage;
    }

    @Override
    public void deleteByCreatorId(NoteCreatorId creatorId) {
        this.deleteNotesStorage.deleteByCreatorId(creatorId);
    }
}
