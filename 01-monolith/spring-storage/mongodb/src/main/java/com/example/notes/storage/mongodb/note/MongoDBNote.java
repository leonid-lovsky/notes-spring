package com.example.notes.storage.mongodb.note;

import com.example.notes.note.model.value.CreatorId;
import com.example.notes.note.model.entity.Note;
import com.example.notes.note.model.value.NoteContent;
import com.example.notes.note.model.value.NoteCreatedAt;
import com.example.notes.note.model.value.NoteId;
import com.example.notes.note.model.value.NoteUpdatedAt;
import com.example.notes.note.model.value.NoteVersion;
import com.example.notes.storage.mongodb.MongoDBConstants;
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

    static MongoDBNote forInsert(Note note) {
        return from(note, null);
    }

    static MongoDBNote forUpdate(Note note) {
        long replacedVersion = note.version().value();
        return from(note, replacedVersion);
    }

    private static MongoDBNote from(Note note, @Nullable Long version) {
        return new MongoDBNote(note.id().value(), version, note.createdAt().value(), note.updatedAt().value(), note.content().value(), note.creatorId().value());
    }

    Note toNote() {
        long versionNumber = Objects.requireNonNull(this.version);
        NoteVersion storedVersion = new NoteVersion(versionNumber);
        NoteCreatedAt storedCreatedAt = new NoteCreatedAt(this.createdAt);
        NoteUpdatedAt storedUpdatedAt = new NoteUpdatedAt(this.updatedAt);
        NoteContent storedContent = new NoteContent(this.content);
        CreatorId creatorId = new CreatorId(this.creatorUUID);
        NoteId storedId = new NoteId(this.uuid);
        return new Note(storedId, storedVersion, storedCreatedAt, storedUpdatedAt, storedContent, creatorId);
    }
}
