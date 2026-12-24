package com.example.notes.note;

import com.example.notes.user.UserId;

import java.util.List;

public interface NoteStorage {

    void create(Note note);

    List<Note> findByCreatorId(UserId creatorId);
}
