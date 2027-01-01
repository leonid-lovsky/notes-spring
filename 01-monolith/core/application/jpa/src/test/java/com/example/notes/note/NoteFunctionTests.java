package com.example.notes.note;

import com.example.notes.core.database.postgresql.PostgreSQLContainerConfiguration;
import com.example.notes.note.domain.NoteContent;
import com.example.notes.note.domain.NoteCreatorId;
import com.example.notes.note.domain.NoteId;
import com.example.notes.note.service.CreateNoteService;
import com.example.notes.note.service.ReadNotesService;
import com.example.notes.user.domain.UserId;
import com.example.notes.user.service.ReadUserService;
import com.example.notes.user.service.UserDeletionStarted;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.modulith.test.ApplicationModuleTest;
import org.springframework.modulith.test.Scenario;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@ApplicationModuleTest(extraIncludes = "core")
@ActiveProfiles("database-postgresql")
@Import(PostgreSQLContainerConfiguration.class)
class NoteFunctionTests {

    @Autowired
    private CreateNoteService createNoteService;

    @Autowired
    private ReadNotesService readNotesService;

    @Test
    void notesStartWithoutTheUsers(@Autowired ObjectProvider<ReadUserService> readUserService) {
        assertThat(readUserService.getIfAvailable()).isNull();
    }

    @Test
    void notesOfADeletedUserAreDeleted(Scenario scenario) {
        UserId userId = new UserId(UUID.randomUUID());
        NoteCreatorId creatorId = new NoteCreatorId(userId.value());
        NoteId noteId = new NoteId(UUID.randomUUID());
        this.createNoteService.create(noteId, new NoteContent("Buy milk"), creatorId);

        scenario.publish(new UserDeletionStarted(userId))
            .andWaitForStateChange(() -> this.readNotesService.readByCreatorId(creatorId), List::isEmpty)
            .andVerify(notes -> assertThat(notes).isEmpty());
    }
}
