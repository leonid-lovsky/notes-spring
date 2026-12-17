package com.example.notes.model;

import jakarta.persistence.*;

import java.util.Objects;

@Entity
@Table(name = "note")
public class Note extends BaseEntity {

    @Column(name = "content", nullable = false, length = Integer.MAX_VALUE)
    private String content;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_uuid", nullable = false, updatable = false)
    private User owner;

    protected Note() {

    }

    public Note(String content, User owner) {
        this.content = Objects.requireNonNull(content, ModelConstants.NOTE_CONTENT_NULL_MESSAGE);
        this.owner = Objects.requireNonNull(owner, ModelConstants.NOTE_OWNER_NULL_MESSAGE);
    }

    public String getContent() {
        return this.content;
    }

    public User getOwner() {
        return this.owner;
    }
}
