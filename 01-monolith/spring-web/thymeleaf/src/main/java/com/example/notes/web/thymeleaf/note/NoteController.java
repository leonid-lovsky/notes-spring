package com.example.notes.web.thymeleaf.note;

import com.example.notes.note.model.CreatorId;
import com.example.notes.note.model.Note;
import com.example.notes.note.model.NoteContent;
import com.example.notes.note.model.NoteId;
import com.example.notes.note.service.CreateNoteService;
import com.example.notes.note.service.ReadNoteService;
import com.example.notes.note.service.ReadNotesService;
import com.example.notes.web.thymeleaf.FormRules;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Controller
public class NoteController {

    private final CreateNoteService createNoteService;
    private final ReadNoteService readNoteService;
    private final ReadNotesService readNotesService;

    public NoteController(CreateNoteService createNoteService, ReadNoteService readNoteService, ReadNotesService readNotesService) {
        this.createNoteService = createNoteService;
        this.readNoteService = readNoteService;
        this.readNotesService = readNotesService;
    }

    @GetMapping(NoteWebConstants.NOTES_URL)
    public String notesPage(Principal principal, Model model) {
        CreatorId creatorId = CreatorId.parse(principal.getName());
        List<Note> notes = this.readNotesService.readByCreatorId(creatorId);
        model.addAttribute(NoteWebConstants.NOTES_ATTRIBUTE, notes);
        return NoteWebConstants.NOTES_VIEW;
    }

    @GetMapping(NoteWebConstants.NOTE_URL)
    public String notePage(@PathVariable(NoteWebConstants.NOTE_ID_VARIABLE) UUID noteUUID, Principal principal, Model model) {
        NoteId noteId = new NoteId(noteUUID);
        CreatorId creatorId = CreatorId.parse(principal.getName());
        Note note = this.readNoteService.readById(noteId, creatorId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        model.addAttribute(NoteWebConstants.NOTE_ATTRIBUTE, note);
        return NoteWebConstants.NOTE_VIEW;
    }

    @GetMapping(NoteWebConstants.NEW_NOTE_URL)
    public String newNotePage(Model model) {
        NoteId noteId = NoteId.random();
        NoteForm noteForm = new NoteForm();
        noteForm.setNoteId(noteId.value());
        model.addAttribute(NoteWebConstants.NOTE_FORM_ATTRIBUTE, noteForm);
        return NoteWebConstants.NOTE_FORM_VIEW;
    }

    @PostMapping(NoteWebConstants.NEW_NOTE_URL)
    public String createNote(@ModelAttribute(NoteWebConstants.NOTE_FORM_ATTRIBUTE) NoteForm noteForm, BindingResult bindingResult, Principal principal, RedirectAttributes redirectAttributes) {
        FormRules.check(bindingResult, NoteWebConstants.CONTENT_FIELD, NoteContent.RULES, noteForm.getContent());
        if (bindingResult.hasErrors()) {
            return NoteWebConstants.NOTE_FORM_VIEW;
        }
        // a note may be empty, so a request without the field is an empty note as well
        String typedContent = Objects.requireNonNullElse(noteForm.getContent(), "");
        NoteContent content = new NoteContent(typedContent);
        CreatorId creatorId = CreatorId.parse(principal.getName());
        // a request without an identifier cannot be recognised when it is sent again, so it is always a note of its own
        UUID noteUUID = Objects.requireNonNullElseGet(noteForm.getNoteId(), UUID::randomUUID);
        NoteId noteId = new NoteId(noteUUID);
        Note note = this.createNoteService.create(noteId, content, creatorId);
        redirectAttributes.addAttribute(NoteWebConstants.NOTE_ID_VARIABLE, note.getId().value());
        return NoteWebConstants.NOTE_REDIRECT;
    }
}
