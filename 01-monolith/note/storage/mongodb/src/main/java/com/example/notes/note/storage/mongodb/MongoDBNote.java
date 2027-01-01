package com.example.notes.note.storage.mongodb;

import com.example.notes.note.domain.NoteCreatorId;
import com.example.notes.note.domain.Note;
import com.example.notes.note.domain.NoteContent;
import com.example.notes.note.domain.NoteId;
import com.example.notes.core.storage.mongodb.MongoDBConstants;
import com.example.notes.note.domain.NoteCreatedAt;
import com.example.notes.note.domain.NoteUpdatedAt;
import com.example.notes.note.domain.NoteVersion;
import org.jspecify.annotations.Nullable;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

@Document(MongoDBNoteConstants.NOTE)
record MongoDBNote(
    @Id UUID uuid,
    @Nullable @Version @Field(MongoDBConstants.VERSION) Long version,
    @Field(MongoDBConstants.CREATED_AT) Instant createdAt,
    @Field(MongoDBConstants.UPDATED_AT) Instant updatedAt,
    @Field(MongoDBNoteConstants.CONTENT) String content,
    @Indexed @Field(MongoDBNoteConstants.CREATOR_UUID) UUID creatorUuid
) {

    static MongoDBNote forInsert(Note note) {
        return new MongoDBNote(note.id().value(), null, note.createdAt().value(), note.updatedAt().value(), note.content().value(), note.creatorId().value());
    }

    static MongoDBNote forUpdate(Note note) {
        Long replacedVersion = note.version().value();
        return new MongoDBNote(note.id().value(), replacedVersion, note.createdAt().value(), note.updatedAt().value(), note.content().value(), note.creatorId().value());
    }

    Note toNote() {
        Long versionNumber = Objects.requireNonNull(this.version);
        NoteVersion storedVersion = new NoteVersion(versionNumber);
        NoteCreatedAt storedCreatedAt = new NoteCreatedAt(this.createdAt);
        NoteUpdatedAt storedUpdatedAt = new NoteUpdatedAt(this.updatedAt);
        NoteContent storedContent = new NoteContent(this.content);
        NoteCreatorId creatorId = new NoteCreatorId(this.creatorUuid);
        NoteId storedId = new NoteId(this.uuid);
        return new Note(storedId, storedContent, creatorId, storedVersion, storedCreatedAt, storedUpdatedAt);
    }
}
