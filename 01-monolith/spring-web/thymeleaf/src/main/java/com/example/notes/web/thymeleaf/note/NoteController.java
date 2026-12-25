package com.example.notes.web.thymeleaf.note;

import com.example.notes.note.model.value.CreatorId;
import com.example.notes.note.model.Note;
import com.example.notes.note.model.value.NoteContent;
import com.example.notes.note.model.value.NoteId;
import com.example.notes.note.model.value.NoteVersion;
import com.example.notes.note.service.CreateNoteService;
import com.example.notes.note.service.ReadNoteService;
import com.example.notes.note.service.ReadNotesService;
import com.example.notes.note.service.UpdateNoteOutcome;
import com.example.notes.note.service.UpdateNoteService;
import com.example.notes.web.thymeleaf.form.FormRules;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.IdGenerator;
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
    private final UpdateNoteService updateNoteService;
    private final IdGenerator idGenerator;

    public NoteController(CreateNoteService createNoteService, ReadNoteService readNoteService, ReadNotesService readNotesService, UpdateNoteService updateNoteService, IdGenerator idGenerator) {
        this.createNoteService = createNoteService;
        this.readNoteService = readNoteService;
        this.readNotesService = readNotesService;
        this.updateNoteService = updateNoteService;
        this.idGenerator = idGenerator;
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
        UUID noteUUID = this.idGenerator.generateId();
        NoteForm noteForm = new NoteForm();
        noteForm.setNoteId(noteUUID);
        model.addAttribute(NoteWebConstants.NOTE_FORM_ATTRIBUTE, noteForm);
        return NoteWebConstants.NOTE_FORM_VIEW;
    }

    @PostMapping(NoteWebConstants.NEW_NOTE_URL)
    public String createNote(@ModelAttribute(NoteWebConstants.NOTE_FORM_ATTRIBUTE) NoteForm noteForm, BindingResult bindingResult, Principal principal, RedirectAttributes redirectAttributes) {
        FormRules.check(bindingResult, NoteWebConstants.CONTENT_FIELD, NoteContent.RULES, noteForm.getContent());
        if (bindingResult.hasErrors()) {
            return NoteWebConstants.NOTE_FORM_VIEW;
        }
        NoteContent content = noteForm.toNoteContent();
        CreatorId creatorId = CreatorId.parse(principal.getName());
        // a request without an identifier cannot be recognised when it is sent again, so it is always a note of its own
        UUID noteUUID = Objects.requireNonNullElseGet(noteForm.getNoteId(), this.idGenerator::generateId);
        NoteId noteId = new NoteId(noteUUID);
        Note note = this.createNoteService.create(noteId, content, creatorId);
        redirectAttributes.addAttribute(NoteWebConstants.NOTE_ID_VARIABLE, note.id().value());
        return NoteWebConstants.NOTE_REDIRECT;
    }

    @GetMapping(NoteWebConstants.EDIT_NOTE_URL)
    public String editNotePage(@PathVariable(NoteWebConstants.NOTE_ID_VARIABLE) UUID noteUUID, Principal principal, Model model) {
        NoteId noteId = new NoteId(noteUUID);
        CreatorId creatorId = CreatorId.parse(principal.getName());
        Note note = this.readNoteService.readById(noteId, creatorId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        NoteForm noteForm = new NoteForm();
        noteForm.setNoteId(noteUUID);
        noteForm.setVersion(note.version().value());
        noteForm.setContent(note.content().value());
        model.addAttribute(NoteWebConstants.NOTE_FORM_ATTRIBUTE, noteForm);
        return NoteWebConstants.NOTE_FORM_VIEW;
    }

    @PostMapping(NoteWebConstants.EDIT_NOTE_URL)
    public String updateNote(@PathVariable(NoteWebConstants.NOTE_ID_VARIABLE) UUID noteUUID, @ModelAttribute(NoteWebConstants.NOTE_FORM_ATTRIBUTE) NoteForm noteForm, BindingResult bindingResult, Principal principal, RedirectAttributes redirectAttributes) {
        FormRules.check(bindingResult, NoteWebConstants.CONTENT_FIELD, NoteContent.RULES, noteForm.getContent());
        if (bindingResult.hasErrors()) {
            return NoteWebConstants.NOTE_FORM_VIEW;
        }
        NoteContent content = noteForm.toNoteContent();
        CreatorId creatorId = CreatorId.parse(principal.getName());
        // a request without a version does not say which text was seen, so it is treated as an outdated one
        long seenVersion = Objects.requireNonNullElse(noteForm.getVersion(), NoteWebConstants.UNKNOWN_VERSION);
        NoteVersion version = new NoteVersion(seenVersion);
        NoteId noteId = new NoteId(noteUUID);
        UpdateNoteOutcome outcome = this.updateNoteService.update(noteId, version, content, creatorId);
        if (outcome == UpdateNoteOutcome.NOT_FOUND) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        if (outcome == UpdateNoteOutcome.OUTDATED) {
            // the newer text stays as it is, and the typed one becomes a note of its own
            UUID otherUUID = this.idGenerator.generateId();
            NoteId otherId = new NoteId(otherUUID);
            Note otherNote = this.createNoteService.create(otherId, content, creatorId);
            redirectAttributes.addAttribute(NoteWebConstants.NOTE_ID_VARIABLE, otherNote.id().value());
            return NoteWebConstants.NOTE_REDIRECT;
        }
        redirectAttributes.addAttribute(NoteWebConstants.NOTE_ID_VARIABLE, noteUUID);
        return NoteWebConstants.NOTE_REDIRECT;
    }
}
