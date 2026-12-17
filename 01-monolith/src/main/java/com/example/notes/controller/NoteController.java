package com.example.notes.controller;

import com.example.notes.model.Note;
import com.example.notes.service.NoteService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.security.Principal;
import java.util.List;
import java.util.UUID;

@Controller
public class NoteController {

    private final NoteService noteService;

    public NoteController(NoteService noteService) {
        this.noteService = noteService;
    }

    @GetMapping(WebConstants.NOTES_URL)
    public String notesPage(Principal principal, Model model) {
        UUID creatorUUID = UUID.fromString(principal.getName());
        List<Note> notes = this.noteService.findByCreatorUUID(creatorUUID);
        model.addAttribute(WebConstants.NOTES_ATTRIBUTE, notes);
        return WebConstants.NOTES_VIEW;
    }

    @GetMapping(WebConstants.NEW_NOTE_URL)
    public String newNotePage(Model model) {
        NoteForm noteForm = new NoteForm();
        model.addAttribute(WebConstants.NOTE_FORM_ATTRIBUTE, noteForm);
        return WebConstants.NOTE_FORM_VIEW;
    }
}
