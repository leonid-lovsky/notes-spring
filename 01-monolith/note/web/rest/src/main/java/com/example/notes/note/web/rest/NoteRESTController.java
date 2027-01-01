package com.example.notes.note.web.rest;

import com.example.notes.note.domain.Note;
import com.example.notes.note.domain.NoteContent;
import com.example.notes.note.domain.NoteCreatorId;
import com.example.notes.note.domain.NoteId;
import com.example.notes.note.domain.NoteVersion;
import com.example.notes.note.service.CreateNoteService;
import com.example.notes.note.service.DeleteNoteService;
import com.example.notes.note.service.ReadNoteService;
import com.example.notes.note.service.ReadNotesService;
import com.example.notes.note.service.UpdateNoteService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.IdGenerator;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.net.URI;
import java.security.Principal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/notes")
class NoteRESTController {

    private final CreateNoteService createNoteService;
    private final ReadNoteService readNoteService;
    private final ReadNotesService readNotesService;
    private final UpdateNoteService updateNoteService;
    private final DeleteNoteService deleteNoteService;
    private final IdGenerator idGenerator;

    public NoteRESTController(CreateNoteService createNoteService, ReadNoteService readNoteService, ReadNotesService readNotesService, UpdateNoteService updateNoteService, DeleteNoteService deleteNoteService, IdGenerator idGenerator) {
        this.createNoteService = createNoteService;
        this.readNoteService = readNoteService;
        this.readNotesService = readNotesService;
        this.updateNoteService = updateNoteService;
        this.deleteNoteService = deleteNoteService;
        this.idGenerator = idGenerator;
    }

    @GetMapping
    public List<NoteResponse> listNotes(Principal principal) {
        NoteCreatorId creatorId = NoteCreatorId.parse(principal.getName());
        return this.readNotesService.readByCreatorId(creatorId).stream()
            .map(NoteResponse::from)
            .toList();
    }

    @GetMapping("/{noteId}")
    public NoteResponse getNote(@PathVariable("noteId") UUID noteUUID, Principal principal) {
        NoteId noteId = new NoteId(noteUUID);
        NoteCreatorId creatorId = NoteCreatorId.parse(principal.getName());
        return this.readNoteService.readById(noteId, creatorId)
            .map(NoteResponse::from)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @PostMapping
    public ResponseEntity<NoteResponse> addNote(@Valid @RequestBody CreateNoteRequest request, Principal principal) {
        NoteContent content = new NoteContent(request.content());
        NoteCreatorId creatorId = NoteCreatorId.parse(principal.getName());
        UUID noteUUID = this.idGenerator.generateId();
        NoteId noteId = new NoteId(noteUUID);
        Note note = this.createNoteService.create(noteId, content, creatorId);
        NoteResponse response = NoteResponse.from(note);
        URI location = URI.create("/api/notes/" + response.id());
        return ResponseEntity.created(location).body(response);
    }

    @PutMapping("/{noteId}")
    public ResponseEntity<NoteResponse> updateNote(@PathVariable("noteId") UUID noteUUID, @Valid @RequestBody UpdateNoteRequest request, Principal principal) {
        NoteId noteId = new NoteId(noteUUID);
        NoteVersion seenVersion = new NoteVersion(request.version());
        NoteContent content = new NoteContent(request.content());
        NoteCreatorId creatorId = NoteCreatorId.parse(principal.getName());
        Note savedNote = this.updateNoteService.update(noteId, seenVersion, content, creatorId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        NoteResponse response = NoteResponse.from(savedNote);
        if (savedNote.id().equals(noteId)) {
            return ResponseEntity.ok(response);
        }
        URI location = URI.create("/api/notes/" + response.id());
        return ResponseEntity.created(location).body(response);
    }

    @DeleteMapping("/{noteId}")
    public ResponseEntity<Void> deleteNote(@PathVariable("noteId") UUID noteUUID, Principal principal) {
        NoteId noteId = new NoteId(noteUUID);
        NoteCreatorId creatorId = NoteCreatorId.parse(principal.getName());
        Optional<Note> deletedNote = this.deleteNoteService.delete(noteId, creatorId);
        if (deletedNote.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return ResponseEntity.noContent().build();
    }
}
