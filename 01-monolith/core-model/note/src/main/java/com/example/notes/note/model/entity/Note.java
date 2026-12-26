package com.example.notes.note.model.entity;

import com.example.notes.note.model.values.NoteCreatorId;
import com.example.notes.note.model.values.NoteContent;
import com.example.notes.note.model.values.NoteId;
import com.example.notes.common.model.entity.Entity;
import com.example.notes.common.model.values.EntityCreatedAt;
import com.example.notes.common.model.values.EntityUpdatedAt;
import com.example.notes.common.model.values.EntityVersion;

public final class Note extends Entity<NoteAttributes, NoteId> {

    public Note(NoteId id, NoteContent content, NoteCreatorId creatorId, EntityVersion version, EntityCreatedAt createdAt, EntityUpdatedAt updatedAt) {
        NoteAttributes attributes = new NoteAttributes(content, creatorId);
        super(id, attributes, version, createdAt, updatedAt);
    }

    public Note(NoteId id, NoteContent content, NoteCreatorId creatorId, EntityCreatedAt createdAt) {
        NoteAttributes attributes = new NoteAttributes(content, creatorId);
        super(id, attributes, createdAt);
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
