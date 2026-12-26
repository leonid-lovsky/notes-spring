package com.example.notes.web.thymeleaf.note;

import com.example.notes.common.model.entity.Entity;
import com.example.notes.common.model.values.EntityCreatedAt;
import com.example.notes.common.model.values.EntityVersion;
import com.example.notes.note.model.entity.Note;
import com.example.notes.note.model.values.NoteContent;
import com.example.notes.note.model.values.NoteCreatorId;
import com.example.notes.note.model.values.NoteId;
import com.example.notes.note.service.CreateNoteService;
import com.example.notes.note.service.ReadNoteService;
import com.example.notes.note.service.ReadNotesService;
import com.example.notes.note.service.UpdateNoteOutcome;
import com.example.notes.note.service.UpdateNoteService;
import com.example.notes.user.service.ReadUserService;
import com.example.notes.web.thymeleaf.security.SecurityConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.util.IdGenerator;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasProperty;
import static org.hamcrest.Matchers.is;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(NoteController.class)
@Import(SecurityConfiguration.class)
@WithMockUser(NoteControllerTests.TEST_CREATOR_ID)
class NoteControllerTests {

    static final String TEST_CREATOR_ID = "7f3c1d1e-5a55-4d0c-9b1e-2f6d3a8c4b10";

    private static final UUID TEST_NOTE_ID = UUID.fromString("0b9d8f3a-2c46-4e57-8a1d-6c5e4f3b2a19");
    private static final UUID OTHER_NOTE_ID = UUID.fromString("c2a7e5d4-9b38-4f61-a0c2-1d3e5f7a9b8c");
    private static final NoteId NOTE_ID = new NoteId(TEST_NOTE_ID);
    private static final NoteCreatorId CREATOR_ID = NoteCreatorId.parse(TEST_CREATOR_ID);
    private static final NoteContent CONTENT = new NoteContent("Buy milk");

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CreateNoteService createNoteService;

    @MockitoBean
    private ReadNoteService readNoteService;

    @MockitoBean
    private ReadNotesService readNotesService;

    @MockitoBean
    private UpdateNoteService updateNoteService;

    @MockitoBean
    private ReadUserService readUserService;

    @MockitoBean
    private IdGenerator idGenerator;

    private Entity<Note, NoteId> milk(NoteId id) {
        Instant createdAt = Instant.parse("2026-12-19T10:15:30.123Z");
        Note attributes = new Note(CONTENT, CREATOR_ID);
        return new Entity<>(id, attributes, new EntityCreatedAt(createdAt));
    }

    @BeforeEach
    void setup() {
        Entity<Note, NoteId> milk = milk(NOTE_ID);
        given(this.readNotesService.readByCreatorId(CREATOR_ID)).willReturn(List.of(milk));
        given(this.readNoteService.readById(NOTE_ID, CREATOR_ID)).willReturn(Optional.of(milk));
        given(this.idGenerator.generateId()).willReturn(OTHER_NOTE_ID);
    }

    @Test
    void showNotesList() throws Exception {
        this.mockMvc.perform(get("/notes"))
            .andExpect(status().isOk())
            .andExpect(model().attribute("notes", List.of(milk(NOTE_ID))))
            .andExpect(view().name("notes/notesList"));
    }

    @Test
    @WithAnonymousUser
    void showNotesListWithoutSignIn() throws Exception {
        this.mockMvc.perform(get("/notes"))
            .andExpect(redirectedUrl("/login"));
    }

    @Test
    void showNote() throws Exception {
        this.mockMvc.perform(get("/notes/{noteId}", TEST_NOTE_ID))
            .andExpect(status().isOk())
            .andExpect(model().attribute("note", milk(NOTE_ID)))
            .andExpect(content().string(containsString("Buy milk")))
            .andExpect(view().name("notes/noteDetails"));
    }

    @Test
    void showNoteNotFound() throws Exception {
        this.mockMvc.perform(get("/notes/{noteId}", OTHER_NOTE_ID))
            .andExpect(status().isNotFound());
    }

    @Test
    void initCreationForm() throws Exception {
        this.mockMvc.perform(get("/notes/new"))
            .andExpect(status().isOk())
            .andExpect(model().attribute("noteForm", hasProperty("noteId", is(OTHER_NOTE_ID))))
            .andExpect(view().name("notes/createOrUpdateNoteForm"));
    }

    @Test
    void processCreationFormSuccess() throws Exception {
        given(this.createNoteService.create(NOTE_ID, CONTENT, CREATOR_ID)).willReturn(milk(NOTE_ID));

        this.mockMvc.perform(post("/notes/new").with(csrf()).param("noteId", TEST_NOTE_ID.toString()).param("content", "Buy milk"))
            .andExpect(redirectedUrl("/notes/" + TEST_NOTE_ID))
            .andExpect(flash().attribute("message", "note.created"));
    }

    @Test
    void processCreationFormHasErrors() throws Exception {
        this.mockMvc.perform(post("/notes/new").with(csrf()).param("noteId", TEST_NOTE_ID.toString()).param("content", "Buy milk\u0000"))
            .andExpect(status().isOk())
            .andExpect(model().attributeHasFieldErrorCode("noteForm", "content", "note.content.characters"))
            .andExpect(view().name("notes/createOrUpdateNoteForm"));

        verifyNoInteractions(this.createNoteService);
    }

    @Test
    void initUpdateForm() throws Exception {
        this.mockMvc.perform(get("/notes/{noteId}/edit", TEST_NOTE_ID))
            .andExpect(status().isOk())
            .andExpect(model().attribute("noteForm", hasProperty("content", is("Buy milk"))))
            .andExpect(model().attribute("noteForm", hasProperty("version", is(0L))))
            .andExpect(view().name("notes/createOrUpdateNoteForm"));
    }

    @Test
    void initUpdateFormNotFound() throws Exception {
        this.mockMvc.perform(get("/notes/{noteId}/edit", OTHER_NOTE_ID))
            .andExpect(status().isNotFound());
    }

    @Test
    void processUpdateFormSuccess() throws Exception {
        given(this.updateNoteService.update(NOTE_ID, EntityVersion.INITIAL, CONTENT, CREATOR_ID)).willReturn(UpdateNoteOutcome.UPDATED);

        this.mockMvc.perform(post("/notes/{noteId}/edit", TEST_NOTE_ID).with(csrf()).param("version", "0").param("content", "Buy milk"))
            .andExpect(redirectedUrl("/notes/" + TEST_NOTE_ID))
            .andExpect(flash().attribute("message", "note.updated"));

        verifyNoInteractions(this.createNoteService);
    }

    @Test
    void processUpdateFormHasErrors() throws Exception {
        this.mockMvc.perform(post("/notes/{noteId}/edit", TEST_NOTE_ID).with(csrf()).param("version", "0").param("content", "Buy milk\u0000"))
            .andExpect(status().isOk())
            .andExpect(model().attributeHasFieldErrorCode("noteForm", "content", "note.content.characters"))
            .andExpect(view().name("notes/createOrUpdateNoteForm"));

        verifyNoInteractions(this.updateNoteService);
    }

    @Test
    void processUpdateFormOutdated() throws Exception {
        NoteId otherNoteId = new NoteId(OTHER_NOTE_ID);
        given(this.updateNoteService.update(NOTE_ID, EntityVersion.INITIAL, CONTENT, CREATOR_ID)).willReturn(UpdateNoteOutcome.OUTDATED);
        given(this.createNoteService.create(otherNoteId, CONTENT, CREATOR_ID)).willReturn(milk(otherNoteId));

        this.mockMvc.perform(post("/notes/{noteId}/edit", TEST_NOTE_ID).with(csrf()).param("version", "0").param("content", "Buy milk"))
            .andExpect(redirectedUrl("/notes/" + OTHER_NOTE_ID))
            .andExpect(flash().attribute("message", "note.created"));
    }

    @Test
    void processUpdateFormNotFound() throws Exception {
        given(this.updateNoteService.update(NOTE_ID, EntityVersion.INITIAL, CONTENT, CREATOR_ID)).willReturn(UpdateNoteOutcome.NOT_FOUND);

        this.mockMvc.perform(post("/notes/{noteId}/edit", TEST_NOTE_ID).with(csrf()).param("version", "0").param("content", "Buy milk"))
            .andExpect(status().isNotFound());
    }
}
