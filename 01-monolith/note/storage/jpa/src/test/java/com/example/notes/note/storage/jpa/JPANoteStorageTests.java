package com.example.notes.note.storage.jpa;

import com.example.notes.core.database.mysql.MySQLContainerConfiguration;
import com.example.notes.note.domain.Note;
import com.example.notes.note.domain.NoteContent;
import com.example.notes.note.domain.NoteCreatedAt;
import com.example.notes.note.domain.NoteCreatorId;
import com.example.notes.note.domain.NoteId;
import com.example.notes.note.domain.NoteUpdatedAt;
import com.example.notes.note.storage.NoteCreation;
import com.example.notes.note.storage.NoteUpdate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.context.ActiveProfiles;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles({"storage-jpa", "database-mysql"})
@Import({JPANoteStorage.class, MySQLContainerConfiguration.class})
class JPANoteStorageTests {

    private static final NoteCreatedAt CREATED_AT = new NoteCreatedAt(Instant.parse("2026-12-19T10:15:30.123Z"));
    private static final NoteUpdatedAt UPDATED_AT = new NoteUpdatedAt(Instant.parse("2026-12-20T10:15:30.123Z"));
    private static final NoteContent CONTENT = new NoteContent("Купить молоко 😀");
    private static final NoteContent OTHER_CONTENT = new NoteContent("Купить хлеб");

    @Autowired
    private JPANoteStorage noteStorage;

    @Autowired
    private JdbcClient jdbcClient;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void noteIsStoredUnderTheseNames() {
        Note note = newNote();

        NoteCreation creation = this.noteStorage.create(note);
        String content = this.jdbcClient.sql("select `content` from `note` where `version` = 0").query(String.class).single();

        assertThat(creation).isEqualTo(NoteCreation.CREATED);
        assertThat(content).isEqualTo("Купить молоко 😀");
    }

    @Test
    void versionGrowsWithEveryUpdate() {
        Note note = newNote();
        this.noteStorage.create(note);

        NoteUpdate update = this.noteStorage.update(note.withContent(OTHER_CONTENT, UPDATED_AT));
        Note storedNote = this.noteStorage.readById(note.id()).orElseThrow();

        assertThat(update).isEqualTo(NoteUpdate.UPDATED);
        assertThat(storedNote.version().value()).isEqualTo(1);
        assertThat(storedNote.content()).isEqualTo(OTHER_CONTENT);
    }

    @Test
    void notesOfOneCreatorAreDeleted() {
        Note note = newNote();
        Note noteOfAnotherCreator = newNote();
        this.noteStorage.create(note);
        this.noteStorage.create(noteOfAnotherCreator);

        this.noteStorage.deleteByCreatorId(note.creatorId());

        assertThat(this.noteStorage.readByCreatorId(note.creatorId())).isEmpty();
        assertThat(this.noteStorage.readByCreatorId(noteOfAnotherCreator.creatorId())).containsExactly(noteOfAnotherCreator);
    }

    @Test
    void deletedNoteIsForgottenInTheSameTransaction() {
        Note note = newNote();
        UUID noteUUID = note.id().value();
        this.noteStorage.create(note);
        JPANote storedNote = this.entityManager.find(JPANote.class, noteUUID);

        this.noteStorage.delete(note.id());

        assertThat(storedNote).isNotNull();
        assertThat(this.entityManager.find(JPANote.class, noteUUID)).isNull();
    }

    private static Note newNote() {
        NoteId noteId = new NoteId(UUID.randomUUID());
        NoteCreatorId creatorId = new NoteCreatorId(UUID.randomUUID());
        return new Note(noteId, CONTENT, creatorId, CREATED_AT);
    }
}
