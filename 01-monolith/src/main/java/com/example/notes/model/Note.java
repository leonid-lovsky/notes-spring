package com.example.notes.model;

import jakarta.persistence.*;

import java.util.Objects;

@Entity
@Table(name = "note")
public class Note extends BaseEntity {

    @Column(name = "content", nullable = false, length = Integer.MAX_VALUE)
    private String content;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "creator_uuid", nullable = false, updatable = false)
    private User creator;

    protected Note() {

    }

    public Note(String content, User creator) {
        this.content = Objects.requireNonNull(content, ModelConstants.NOTE_CONTENT_NULL_MESSAGE);
        this.creator = Objects.requireNonNull(creator, ModelConstants.NOTE_CREATOR_NULL_MESSAGE);
    }

    public String getContent() {
        return this.content;
    }

    public User getCreator() {
        return this.creator;
    }
}
