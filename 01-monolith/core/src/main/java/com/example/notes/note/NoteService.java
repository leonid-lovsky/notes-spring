package com.example.notes.note;

import com.example.notes.user.UserId;

import java.util.List;

public interface NoteService {

    Note create(NoteContent content, UserId creatorId);

    List<Note> findByCreatorId(UserId creatorId);
}
