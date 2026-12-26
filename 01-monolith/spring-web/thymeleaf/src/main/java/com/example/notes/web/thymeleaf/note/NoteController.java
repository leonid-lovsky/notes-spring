package com.example.notes.web.thymeleaf.note;

import com.example.notes.common.model.entity.Entity;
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
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.IdGenerator;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Controller
class NoteController {

    private static final String VIEWS_NOTE_CREATE_OR_UPDATE_FORM = "notes/createOrUpdateNoteForm";
    private static final Long UNKNOWN_VERSION = -1L;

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

    @InitBinder("noteForm")
    public void initNoteFormBinder(WebDataBinder dataBinder) {
        dataBinder.setValidator(new NoteFormValidator());
        dataBinder.setAllowedFields("noteId", "version", "content");
    }

    @GetMapping("/notes")
    public String showNotesList(Principal principal, Model model) {
        NoteCreatorId creatorId = NoteCreatorId.parse(principal.getName());
        List<Entity<Note, NoteId>> notes = this.readNotesService.readByCreatorId(creatorId);
        model.addAttribute("notes", notes);
        return "notes/notesList";
    }

    @GetMapping("/notes/{noteId}")
    public ModelAndView showNote(@PathVariable("noteId") UUID noteUUID, Principal principal) {
        ModelAndView modelAndView = new ModelAndView("notes/noteDetails");
        NoteId noteId = new NoteId(noteUUID);
        NoteCreatorId creatorId = NoteCreatorId.parse(principal.getName());
        Entity<Note, NoteId> note = this.readNoteService.readById(noteId, creatorId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        modelAndView.addObject("note", note);
        return modelAndView;
    }

    @GetMapping("/notes/new")
    public String initCreationForm(Model model) {
        UUID noteUUID = this.idGenerator.generateId();
        NoteForm noteForm = new NoteForm();
        noteForm.setNoteId(noteUUID);
        model.addAttribute("noteForm", noteForm);
        return VIEWS_NOTE_CREATE_OR_UPDATE_FORM;
    }

    @PostMapping("/notes/new")
    public String processCreationForm(@Valid NoteForm noteForm, BindingResult bindingResult, Principal principal, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return VIEWS_NOTE_CREATE_OR_UPDATE_FORM;
        }
        NoteContent content = noteForm.toNoteContent();
        NoteCreatorId creatorId = NoteCreatorId.parse(principal.getName());
        UUID noteUUID = Objects.requireNonNullElseGet(noteForm.getNoteId(), this.idGenerator::generateId);
        NoteId noteId = new NoteId(noteUUID);
        Entity<Note, NoteId> note = this.createNoteService.create(noteId, content, creatorId);
        redirectAttributes.addFlashAttribute("message", "note.created");
        return "redirect:/notes/" + note.id().value();
    }

    @GetMapping("/notes/{noteId}/edit")
    public String initUpdateForm(@PathVariable("noteId") UUID noteUUID, Principal principal, Model model) {
        NoteId noteId = new NoteId(noteUUID);
        NoteCreatorId creatorId = NoteCreatorId.parse(principal.getName());
        Entity<Note, NoteId> note = this.readNoteService.readById(noteId, creatorId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        NoteForm noteForm = new NoteForm();
        noteForm.setNoteId(noteUUID);
        noteForm.setVersion(note.version().value());
        noteForm.setContent(note.attributes().content().value());
        model.addAttribute("noteForm", noteForm);
        return VIEWS_NOTE_CREATE_OR_UPDATE_FORM;
    }

    @PostMapping("/notes/{noteId}/edit")
    public String processUpdateForm(@PathVariable("noteId") UUID noteUUID, @Valid NoteForm noteForm, BindingResult bindingResult, Principal principal, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return VIEWS_NOTE_CREATE_OR_UPDATE_FORM;
        }
        NoteContent content = noteForm.toNoteContent();
        NoteCreatorId creatorId = NoteCreatorId.parse(principal.getName());
        Long seenVersionNumber = Objects.requireNonNullElse(noteForm.getVersion(), UNKNOWN_VERSION);
        EntityVersion seenVersion = new EntityVersion(seenVersionNumber);
        NoteId noteId = new NoteId(noteUUID);
        UpdateNoteOutcome outcome = this.updateNoteService.update(noteId, seenVersion, content, creatorId);
        if (outcome == UpdateNoteOutcome.NOT_FOUND) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        if (outcome == UpdateNoteOutcome.OUTDATED) {
            UUID separateNoteUUID = this.idGenerator.generateId();
            NoteId separateNoteId = new NoteId(separateNoteUUID);
            Entity<Note, NoteId> separateNote = this.createNoteService.create(separateNoteId, content, creatorId);
            redirectAttributes.addFlashAttribute("message", "note.created");
            return "redirect:/notes/" + separateNote.id().value();
        }
        redirectAttributes.addFlashAttribute("message", "note.updated");
        return "redirect:/notes/{noteId}";
    }
}
