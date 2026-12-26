package com.example.notes.note.model.entity;

import com.example.notes.note.model.values.NoteCreatorId;
import com.example.notes.note.model.values.NoteContent;
import com.example.notes.note.model.values.NoteId;
import com.example.notes.common.model.entity.Entity;
import com.example.notes.common.model.values.EntityCreatedAt;
import com.example.notes.common.model.values.EntityUpdatedAt;
import com.example.notes.common.model.values.EntityVersion;

public final class Note extends Entity<NoteAttributes, NoteId> {

    public Note(NoteId id, EntityVersion version, EntityCreatedAt createdAt, EntityUpdatedAt updatedAt, NoteContent content, NoteCreatorId creatorId) {
        NoteAttributes attributes = new NoteAttributes(content, creatorId);
        super(id, version, createdAt, updatedAt, attributes);
    }

    public Note(NoteId id, EntityCreatedAt createdAt, NoteContent content, NoteCreatorId creatorId) {
        NoteAttributes attributes = new NoteAttributes(content, creatorId);
        super(id, createdAt, attributes);
    }

    Note(Note previous, NoteAttributes newAttributes, EntityUpdatedAt changedAt) {
        super(previous, newAttributes, changedAt);
    }

    public NoteContent content() {
        return this.attributes().content();
    }

    public NoteCreatorId creatorId() {
        return this.attributes().creatorId();
    }

    public Note withContent(NoteContent newContent, EntityUpdatedAt changedAt) {
        NoteAttributes newAttributes = this.attributes().withContent(newContent);
        return new Note(this, newAttributes, changedAt);
    }
}
