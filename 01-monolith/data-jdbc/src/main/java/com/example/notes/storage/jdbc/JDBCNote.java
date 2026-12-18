package com.example.notes.storage.jdbc;

import com.example.notes.model.Note;
import org.jspecify.annotations.Nullable;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.jdbc.core.mapping.AggregateReference;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.InsertOnlyProperty;
import org.springframework.data.relational.core.mapping.Table;

import java.util.Objects;
import java.util.UUID;

// the version is null until the insert, which tells Spring Data that the record is new
@Table(JDBCConstants.NOTE)
record JDBCNote(
    @Id @Column(JDBCConstants.UUID) UUID uuid,
    @Nullable @Version @Column(JDBCConstants.VERSION) Long version,
    @Column(JDBCConstants.CONTENT) String content,
    @InsertOnlyProperty @Column(JDBCConstants.CREATOR_UUID) AggregateReference<JDBCUser, UUID> creator
) {

    static JDBCNote from(Note note) {
        AggregateReference<JDBCUser, UUID> creator = AggregateReference.to(note.getCreatorUUID());
        return new JDBCNote(note.getUUID(), null, note.getContent(), creator);
    }

    Note toNote() {
        long storedVersion = Objects.requireNonNull(this.version);
        UUID creatorUUID = Objects.requireNonNull(this.creator.getId());
        return new Note(this.uuid, storedVersion, this.content, creatorUUID);
    }
}
