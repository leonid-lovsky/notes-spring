package com.example.notes.storage.mongodb.note;

import com.example.notes.common.model.entity.Entity;
import com.example.notes.note.model.values.NoteCreatorId;
import com.example.notes.note.model.entity.Note;
import com.example.notes.note.model.values.NoteContent;
import com.example.notes.note.model.values.NoteId;
import com.example.notes.storage.mongodb.MongoDBConstants;
import com.example.notes.common.model.values.EntityCreatedAt;
import com.example.notes.common.model.values.EntityUpdatedAt;
import com.example.notes.common.model.values.EntityVersion;
import org.jspecify.annotations.Nullable;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

@Document(MongoDBConstants.NOTE)
record MongoDBNote(
    @Id UUID uuid,
    @Nullable @Version @Field(MongoDBConstants.VERSION) Long version,
    @Field(MongoDBConstants.CREATED_AT) Instant createdAt,
    @Field(MongoDBConstants.UPDATED_AT) Instant updatedAt,
    @Field(MongoDBConstants.CONTENT) String content,
    @Indexed @Field(MongoDBConstants.CREATOR_UUID) UUID creatorUUID
) {

    static MongoDBNote forInsert(Entity<Note, NoteId> note) {
        return new MongoDBNote(note.id().value(), null, note.createdAt().value(), note.updatedAt().value(), note.attributes().content().value(), note.attributes().creatorId().value());
    }

    static MongoDBNote forUpdate(Entity<Note, NoteId> note) {
        Long replacedVersion = note.version().value();
        return new MongoDBNote(note.id().value(), replacedVersion, note.createdAt().value(), note.updatedAt().value(), note.attributes().content().value(), note.attributes().creatorId().value());
    }

    Entity<Note, NoteId> toNote() {
        Long versionNumber = Objects.requireNonNull(this.version);
        EntityVersion storedVersion = new EntityVersion(versionNumber);
        EntityCreatedAt storedCreatedAt = new EntityCreatedAt(this.createdAt);
        EntityUpdatedAt storedUpdatedAt = new EntityUpdatedAt(this.updatedAt);
        NoteContent storedContent = new NoteContent(this.content);
        NoteCreatorId creatorId = new NoteCreatorId(this.creatorUUID);
        NoteId storedId = new NoteId(this.uuid);
        Note storedAttributes = new Note(storedContent, creatorId);
        return new Entity<>(storedId, storedAttributes, storedVersion, storedCreatedAt, storedUpdatedAt);
    }
}
