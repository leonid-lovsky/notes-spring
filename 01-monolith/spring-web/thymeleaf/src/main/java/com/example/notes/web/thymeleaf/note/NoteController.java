package com.example.notes.web.thymeleaf.note;

import com.example.notes.note.model.Note;
import com.example.notes.note.port.in.FindNotesUseCase;
import com.example.notes.user.model.UserId;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.security.Principal;
import java.util.List;

@Controller
public class NoteController {

    private final FindNotesUseCase findNotesUseCase;

    public NoteController(FindNotesUseCase findNotesUseCase) {
        this.findNotesUseCase = findNotesUseCase;
    }

    @GetMapping(NoteWebConstants.NOTES_URL)
    public String notesPage(Principal principal, Model model) {
        UserId creatorId = UserId.parse(principal.getName());
        List<Note> notes = this.findNotesUseCase.findByCreatorId(creatorId);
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
