package com.example.notes.service;

import com.example.notes.model.Note;
import com.example.notes.model.User;

public interface NoteService {

    Note create(String content, User owner);
}
