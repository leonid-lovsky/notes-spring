package com.example.notes.web.thymeleaf.note;

import com.example.notes.note.model.CreatorId;
import com.example.notes.note.model.Note;
import com.example.notes.note.model.NoteContent;
import com.example.notes.note.usecase.CreateNoteUseCase;
import com.example.notes.note.usecase.ReadNotesUseCase;
import com.example.notes.web.thymeleaf.FormRules;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import java.security.Principal;
import java.util.List;
import java.util.Objects;

@Controller
public class NoteController {

    private final CreateNoteUseCase createNoteUseCase;
    private final ReadNotesUseCase readNotesUseCase;

    public NoteController(CreateNoteUseCase createNoteUseCase, ReadNotesUseCase readNotesUseCase) {
        this.createNoteUseCase = createNoteUseCase;
        this.readNotesUseCase = readNotesUseCase;
    }

    @GetMapping(NoteWebConstants.NOTES_URL)
    public String notesPage(Principal principal, Model model) {
        CreatorId creatorId = CreatorId.parse(principal.getName());
        List<Note> notes = this.readNotesUseCase.readByCreatorId(creatorId);
        model.addAttribute(NoteWebConstants.NOTES_ATTRIBUTE, notes);
        return NoteWebConstants.NOTES_VIEW;
    }

    @GetMapping(NoteWebConstants.NEW_NOTE_URL)
    public String newNotePage(Model model) {
        NoteForm noteForm = new NoteForm();
        model.addAttribute(NoteWebConstants.NOTE_FORM_ATTRIBUTE, noteForm);
        return NoteWebConstants.NOTE_FORM_VIEW;
    }

    @PostMapping(NoteWebConstants.NEW_NOTE_URL)
    public String createNote(@ModelAttribute(NoteWebConstants.NOTE_FORM_ATTRIBUTE) NoteForm noteForm, BindingResult bindingResult, Principal principal) {
        FormRules.check(bindingResult, NoteWebConstants.CONTENT_FIELD, NoteContent.RULES, noteForm.getContent());
        if (bindingResult.hasErrors()) {
            return NoteWebConstants.NOTE_FORM_VIEW;
        }
        // a note may be empty, so a request without the field is an empty note as well
        String typedContent = Objects.requireNonNullElse(noteForm.getContent(), "");
        NoteContent content = new NoteContent(typedContent);
        CreatorId creatorId = CreatorId.parse(principal.getName());
        this.createNoteUseCase.create(content, creatorId);
        return NoteWebConstants.NOTES_REDIRECT;
    }
}
