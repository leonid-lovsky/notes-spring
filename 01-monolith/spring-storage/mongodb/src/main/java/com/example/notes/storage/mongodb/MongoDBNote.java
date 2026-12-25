package com.example.notes.storage.mongodb;

import com.example.notes.note.model.CreatorId;
import com.example.notes.note.model.Note;
import com.example.notes.note.model.NoteContent;
import com.example.notes.note.model.NoteCreatedAt;
import com.example.notes.note.model.NoteId;
import com.example.notes.note.model.NoteUpdatedAt;
import com.example.notes.note.model.NoteVersion;
import org.jspecify.annotations.Nullable;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

// the version is null until the insert, which tells Spring Data that the record is new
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

    // the version tells the update which stored one it may replace
    static MongoDBNote forUpdate(Note note) {
        return from(note, note.getVersion().value());
    }

    private static MongoDBNote from(Note note, @Nullable Long version) {
        return new MongoDBNote(note.getId().value(), version, note.getCreatedAt().value(), note.getUpdatedAt().value(), note.getContent().value(), note.getCreatorId().value());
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
