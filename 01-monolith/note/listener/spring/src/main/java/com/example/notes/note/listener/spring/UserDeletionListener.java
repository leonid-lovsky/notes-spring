package com.example.notes.note.listener.spring;

import com.example.notes.note.domain.NoteCreatorId;
import com.example.notes.note.service.DeleteNotesService;
import com.example.notes.user.service.UserDeletionStarted;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
class UserDeletionListener {

    private final DeleteNotesService deleteNotesService;

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    UserDeletionListener(DeleteNotesService deleteNotesService) {
        this.deleteNotesService = deleteNotesService;
    }

    @EventListener
    void deleteNotesOfTheUser(UserDeletionStarted deletionStarted) {
        NoteCreatorId creatorId = new NoteCreatorId(deletionStarted.id().value());
        this.deleteNotesService.deleteByCreatorId(creatorId);
    }
}
