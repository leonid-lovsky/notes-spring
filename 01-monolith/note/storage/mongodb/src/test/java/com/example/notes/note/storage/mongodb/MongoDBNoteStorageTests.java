package com.example.notes.note.storage.mongodb;

import com.example.notes.core.database.mongodb.MongoDBContainerConfiguration;
import com.example.notes.note.domain.Note;
import com.example.notes.note.domain.NoteContent;
import com.example.notes.note.domain.NoteCreatedAt;
import com.example.notes.note.domain.NoteCreatorId;
import com.example.notes.note.domain.NoteId;
import com.example.notes.note.domain.NoteUpdatedAt;
import com.example.notes.note.storage.NoteCreation;
import com.example.notes.note.storage.NoteUpdate;
import org.bson.Document;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.mongodb.test.autoconfigure.DataMongoTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.mongodb.core.MongoOperations;
import org.springframework.test.context.ActiveProfiles;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataMongoTest
@ActiveProfiles({"storage-mongodb", "database-mongodb"})
@Import({MongoDBNoteStorage.class, MongoDBContainerConfiguration.class})
class MongoDBNoteStorageTests {

    private static final NoteCreatedAt CREATED_AT = new NoteCreatedAt(Instant.parse("2026-12-19T10:15:30.123Z"));
    private static final NoteUpdatedAt UPDATED_AT = new NoteUpdatedAt(Instant.parse("2026-12-20T10:15:30.123Z"));
    private static final NoteContent CONTENT = new NoteContent("Купить молоко 😀");
    private static final NoteContent OTHER_CONTENT = new NoteContent("Купить хлеб");

    @Autowired
    private MongoDBNoteStorage noteStorage;

    @Autowired
    private MongoOperations mongoOperations;

    @Test
    void noteIsStoredUnderTheseNames() {
        Note note = newNote();

        NoteCreation creation = this.noteStorage.create(note);
        Document document = this.mongoOperations.getCollection("note").find(new Document("_id", note.id().value())).first();

        assertThat(creation).isEqualTo(NoteCreation.CREATED);
        assertThat(document).containsEntry("content", "Купить молоко 😀").containsEntry("version", 0L).containsKeys("creator_uuid", "created_at", "updated_at");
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

    private static Note newNote() {
        NoteId noteId = new NoteId(UUID.randomUUID());
        NoteCreatorId creatorId = new NoteCreatorId(UUID.randomUUID());
        return new Note(noteId, CONTENT, creatorId, CREATED_AT);
    }
}
