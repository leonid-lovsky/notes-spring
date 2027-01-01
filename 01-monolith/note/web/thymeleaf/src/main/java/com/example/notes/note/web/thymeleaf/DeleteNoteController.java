package com.example.notes.note.web.thymeleaf;

import com.example.notes.note.domain.Note;
import com.example.notes.note.domain.NoteCreatorId;
import com.example.notes.note.domain.NoteId;
import com.example.notes.note.service.DeleteNoteService;
import com.example.notes.note.service.ReadNoteService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.Optional;
import java.util.UUID;

@Controller
class DeleteNoteController {

    private final ReadNoteService readNoteService;
    private final DeleteNoteService deleteNoteService;

    public DeleteNoteController(ReadNoteService readNoteService, DeleteNoteService deleteNoteService) {
        this.readNoteService = readNoteService;
        this.deleteNoteService = deleteNoteService;
    }

    @GetMapping("/notes/{noteId}/delete")
    public String initDeleteForm(@PathVariable("noteId") UUID noteUUID, Principal principal, Model model) {
        NoteId noteId = new NoteId(noteUUID);
        NoteCreatorId creatorId = NoteCreatorId.parse(principal.getName());
        Note note = this.readNoteService.readById(noteId, creatorId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        DeleteNoteForm deleteNoteForm = new DeleteNoteForm();
        model.addAttribute("note", note);
        model.addAttribute("deleteNoteForm", deleteNoteForm);
        return "notes/deleteNote";
    }

    @PostMapping("/notes/{noteId}/delete")
    public String processDeleteForm(@PathVariable("noteId") UUID noteUUID, Principal principal, RedirectAttributes redirectAttributes) {
        NoteId noteId = new NoteId(noteUUID);
        NoteCreatorId creatorId = NoteCreatorId.parse(principal.getName());
        Optional<Note> deletedNote = this.deleteNoteService.delete(noteId, creatorId);
        if (deletedNote.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        redirectAttributes.addFlashAttribute("message", "note.deleted");
        return "redirect:/notes";
    }
}
