package com.example.notes.model;

import jakarta.persistence.*;

import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "note")
public class Note {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "uuid", nullable = false, unique = true, updatable = false)
    private UUID uuid;

    @Column(name = "content", nullable = false)
    private String content;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false, updatable = false)
    private User owner;

    protected Note() {

    }

    public Note(String content, User owner) {
        Objects.requireNonNull(content, "content must not be null");
        Objects.requireNonNull(owner, "owner must not be null");
        this.uuid = UUID.randomUUID();
        this.content = content;
        this.owner = owner;
    }

    public UUID getUUID() {
        return this.uuid;
    }

    public String getContent() {
        return this.content;
    }

    public User getOwner() {
        return this.owner;
    }
}
