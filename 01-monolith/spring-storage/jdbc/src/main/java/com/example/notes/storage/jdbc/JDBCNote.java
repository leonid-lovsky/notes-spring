package com.example.notes.storage.jdbc;

import com.example.notes.note.model.CreatorId;
import com.example.notes.note.model.Note;
import com.example.notes.note.model.NoteContent;
import com.example.notes.note.model.NoteId;
import org.jspecify.annotations.Nullable;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.jdbc.core.mapping.AggregateReference;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.InsertOnlyProperty;
import org.springframework.data.relational.core.mapping.Table;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

// the version is null until the insert, which tells Spring Data that the record is new
@Table(JDBCConstants.NOTE)
record JDBCNote(
    @Id @Column(JDBCConstants.UUID) UUID uuid,
    @Nullable @Version @Column(JDBCConstants.VERSION) Long version,
    @InsertOnlyProperty @Column(JDBCConstants.CREATED_AT) Instant createdAt,
    @Column(JDBCConstants.UPDATED_AT) Instant updatedAt,
    @Column(JDBCConstants.CONTENT) String content,
    @InsertOnlyProperty @Column(JDBCConstants.CREATOR_UUID) AggregateReference<JDBCUser, UUID> creator
) {

    static JDBCNote forInsert(Note note) {
        return from(note, null);
    }

    // the version tells the update which stored one it may replace
    static JDBCNote forUpdate(Note note) {
        return from(note, note.getVersion());
    }

    private static JDBCNote from(Note note, @Nullable Long version) {
        AggregateReference<JDBCUser, UUID> creator = AggregateReference.to(note.getCreatorId().value());
        return new JDBCNote(note.getId().value(), version, note.getCreatedAt(), note.getUpdatedAt(), note.getContent().value(), creator);
    }

    Note toNote() {
        long storedVersion = Objects.requireNonNull(this.version);
        UUID creatorUUID = Objects.requireNonNull(this.creator.getId());
        CreatorId creatorId = new CreatorId(creatorUUID);
        NoteContent storedContent = new NoteContent(this.content);
        NoteId storedId = new NoteId(this.uuid);
        return new Note(storedId, storedVersion, this.createdAt, this.updatedAt, storedContent, creatorId);
    }
}
