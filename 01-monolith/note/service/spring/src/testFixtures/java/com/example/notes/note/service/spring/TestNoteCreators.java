package com.example.notes.note.service.spring;

import com.example.notes.note.domain.NoteCreatorId;
import com.example.notes.user.domain.Password;
import com.example.notes.user.domain.User;
import com.example.notes.user.domain.Username;
import com.example.notes.user.service.CreateUserService;

import java.util.UUID;

record TestNoteCreators(CreateUserService createUserService) {

    private static final Password PASSWORD = new Password("correct horse");

    NoteCreatorId newCreatorId() {
        String uniquePart = UUID.randomUUID().toString().substring(0, 8);
        Username username = new Username("Bob-" + uniquePart);
        User user = this.createUserService.create(username, PASSWORD);
        return new NoteCreatorId(user.id().value());
    }
}
