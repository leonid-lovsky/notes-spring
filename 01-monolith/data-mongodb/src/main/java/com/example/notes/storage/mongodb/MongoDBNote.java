package com.example.notes.storage.mongodb;

import com.example.notes.model.Note;
import com.example.notes.storage.StorageConstants;
import org.jspecify.annotations.Nullable;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.util.Objects;
import java.util.UUID;

// the version is null until the insert, which tells Spring Data that the record is new
@Document(StorageConstants.NOTE)
record MongoDBNote(
    @Id UUID uuid,
    @Nullable @Version @Field(StorageConstants.VERSION) Long version,
    @Field(StorageConstants.CONTENT) String content,
    @Indexed @Field(StorageConstants.CREATOR_UUID) UUID creatorUUID
) {

    static MongoDBNote from(Note note) {
        return new MongoDBNote(note.getUUID(), null, note.getContent(), note.getCreatorUUID());
    }

    Note toNote() {
        long storedVersion = Objects.requireNonNull(this.version);
        return new Note(this.uuid, storedVersion, this.content, this.creatorUUID);
    }
}
