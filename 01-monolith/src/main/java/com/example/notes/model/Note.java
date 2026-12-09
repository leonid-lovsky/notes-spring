package com.example.notes.model;

import jakarta.persistence.*;

import java.util.Objects;

@Entity
@Table(name = "note")
public class Note extends BaseEntity {

    @Column(name = "content", nullable = false, length = Integer.MAX_VALUE)
    private String content;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false, updatable = false)
    private User owner;

    protected Note() {

    }

    public Note(String content, User owner) {
        Objects.requireNonNull(content, "content must not be null");
        Objects.requireNonNull(owner, "owner must not be null");
        this.content = content;
        this.owner = owner;
    }

    public String getContent() {
        return this.content;
    }

    public User getOwner() {
        return this.owner;
    }
}
