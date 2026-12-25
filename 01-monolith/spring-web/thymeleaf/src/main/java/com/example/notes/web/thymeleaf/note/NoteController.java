package com.example.notes.web.thymeleaf.note;

import com.example.notes.note.model.values.NoteCreatorId;
import com.example.notes.note.model.entity.Note;
import com.example.notes.note.model.values.NoteContent;
import com.example.notes.note.model.values.NoteId;
import com.example.notes.note.service.CreateNoteService;
import com.example.notes.note.service.ReadNoteService;
import com.example.notes.note.service.ReadNotesService;
import com.example.notes.note.service.UpdateNoteOutcome;
import com.example.notes.note.service.UpdateNoteService;
import com.example.notes.common.model.values.EntityVersion;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.IdGenerator;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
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
class NoteController {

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

    @InitBinder(NoteWebConstants.NOTE_FORM_ATTRIBUTE)
    public void initNoteFormBinder(WebDataBinder dataBinder) {
        NoteFormValidator validator = new NoteFormValidator();
        dataBinder.setValidator(validator);
    }

    @GetMapping(NoteWebConstants.NOTES_URL)
    public String showNotesList(Principal principal, Model model) {
        NoteCreatorId creatorId = NoteCreatorId.parse(principal.getName());
        List<Note> notes = this.readNotesService.readByCreatorId(creatorId);
        model.addAttribute(NoteWebConstants.NOTES_ATTRIBUTE, notes);
        return NoteWebConstants.NOTES_VIEW;
    }

    @GetMapping(NoteWebConstants.NOTE_URL)
    public String showNote(@PathVariable(NoteWebConstants.NOTE_ID_VARIABLE) UUID noteUUID, Principal principal, Model model) {
        NoteId noteId = new NoteId(noteUUID);
        NoteCreatorId creatorId = NoteCreatorId.parse(principal.getName());
        Note note = this.readNoteService.readById(noteId, creatorId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        model.addAttribute(NoteWebConstants.NOTE_ATTRIBUTE, note);
        return NoteWebConstants.NOTE_VIEW;
    }

    @GetMapping(NoteWebConstants.NEW_NOTE_URL)
    public String initCreationForm(Model model) {
        UUID noteUUID = this.idGenerator.generateId();
        NoteForm noteForm = new NoteForm();
        noteForm.setNoteId(noteUUID);
        model.addAttribute(NoteWebConstants.NOTE_FORM_ATTRIBUTE, noteForm);
        return NoteWebConstants.NOTE_FORM_VIEW;
    }

    @PostMapping(NoteWebConstants.NEW_NOTE_URL)
    public String processCreationForm(@Validated @ModelAttribute(NoteWebConstants.NOTE_FORM_ATTRIBUTE) NoteForm noteForm, BindingResult bindingResult, Principal principal, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return NoteWebConstants.NOTE_FORM_VIEW;
        }
        NoteContent content = noteForm.toNoteContent();
        NoteCreatorId creatorId = NoteCreatorId.parse(principal.getName());
        UUID noteUUID = Objects.requireNonNullElseGet(noteForm.getNoteId(), this.idGenerator::generateId);
        NoteId noteId = new NoteId(noteUUID);
        Note note = this.createNoteService.create(noteId, content, creatorId);
        redirectAttributes.addAttribute(NoteWebConstants.NOTE_ID_VARIABLE, note.id().value());
        return NoteWebConstants.NOTE_REDIRECT;
    }

    @GetMapping(NoteWebConstants.EDIT_NOTE_URL)
    public String initUpdateForm(@PathVariable(NoteWebConstants.NOTE_ID_VARIABLE) UUID noteUUID, Principal principal, Model model) {
        NoteId noteId = new NoteId(noteUUID);
        NoteCreatorId creatorId = NoteCreatorId.parse(principal.getName());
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
    public String processUpdateForm(@PathVariable(NoteWebConstants.NOTE_ID_VARIABLE) UUID noteUUID, @Validated @ModelAttribute(NoteWebConstants.NOTE_FORM_ATTRIBUTE) NoteForm noteForm, BindingResult bindingResult, Principal principal, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return NoteWebConstants.NOTE_FORM_VIEW;
        }
        NoteContent content = noteForm.toNoteContent();
        NoteCreatorId creatorId = NoteCreatorId.parse(principal.getName());
        Long seenVersionNumber = Objects.requireNonNullElse(noteForm.getVersion(), NoteWebConstants.UNKNOWN_VERSION);
        EntityVersion seenVersion = new EntityVersion(seenVersionNumber);
        NoteId noteId = new NoteId(noteUUID);
        UpdateNoteOutcome outcome = this.updateNoteService.update(noteId, seenVersion, content, creatorId);
        if (outcome == UpdateNoteOutcome.NOT_FOUND) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        if (outcome == UpdateNoteOutcome.OUTDATED) {
            UUID separateNoteUUID = this.idGenerator.generateId();
            NoteId separateNoteId = new NoteId(separateNoteUUID);
            Note separateNote = this.createNoteService.create(separateNoteId, content, creatorId);
            redirectAttributes.addAttribute(NoteWebConstants.NOTE_ID_VARIABLE, separateNote.id().value());
            return NoteWebConstants.NOTE_REDIRECT;
        }
        redirectAttributes.addAttribute(NoteWebConstants.NOTE_ID_VARIABLE, noteUUID);
        return NoteWebConstants.NOTE_REDIRECT;
    }
}
