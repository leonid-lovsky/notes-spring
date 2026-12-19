package com.example.notes.web.thymeleaf.note;

import com.example.notes.note.Note;
import com.example.notes.note.NoteService;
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

    @GetMapping(NoteWebConstants.NOTES_URL)
    public String notesPage(Principal principal, Model model) {
        UUID creatorUUID = UUID.fromString(principal.getName());
        List<Note> notes = this.noteService.findByCreatorUUID(creatorUUID);
        model.addAttribute(NoteWebConstants.NOTES_ATTRIBUTE, notes);
        return NoteWebConstants.NOTES_VIEW;
    }

    @GetMapping(NoteWebConstants.NEW_NOTE_URL)
    public String newNotePage(Model model) {
        NoteForm noteForm = new NoteForm();
        model.addAttribute(NoteWebConstants.NOTE_FORM_ATTRIBUTE, noteForm);
        return NoteWebConstants.NOTE_FORM_VIEW;
    }
}
