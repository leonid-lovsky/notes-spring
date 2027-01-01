package com.example.notes.note.web.rest;

import com.example.notes.core.web.rest.ProblemDetailAuthenticationEntryPoint;
import com.example.notes.core.web.rest.ProblemDetailFactory;
import com.example.notes.core.web.rest.RESTSecurityConfiguration;
import com.example.notes.note.domain.Note;
import com.example.notes.note.domain.NoteContent;
import com.example.notes.note.domain.NoteCreatedAt;
import com.example.notes.note.domain.NoteCreatorId;
import com.example.notes.note.domain.NoteId;
import com.example.notes.note.domain.NoteVersion;
import com.example.notes.note.service.CreateNoteService;
import com.example.notes.note.service.DeleteNoteService;
import com.example.notes.note.service.ReadNoteService;
import com.example.notes.note.service.ReadNotesService;
import com.example.notes.note.service.UpdateNoteService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.util.IdGenerator;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(NoteRESTController.class)
@Import({RESTSecurityConfiguration.class, ProblemDetailFactory.class, ProblemDetailAuthenticationEntryPoint.class})
@WithMockUser(NoteRESTControllerTests.TEST_CREATOR_ID)
class NoteRESTControllerTests {

    static final String TEST_CREATOR_ID = "7f3c1d1e-5a55-4d0c-9b1e-2f6d3a8c4b10";

    private static final UUID TEST_NOTE_ID = UUID.fromString("0b9d8f3a-2c46-4e57-8a1d-6c5e4f3b2a19");
    private static final UUID OTHER_NOTE_ID = UUID.fromString("c2a7e5d4-9b38-4f61-a0c2-1d3e5f7a9b8c");
    private static final NoteId NOTE_ID = new NoteId(TEST_NOTE_ID);
    private static final NoteCreatorId CREATOR_ID = NoteCreatorId.parse(TEST_CREATOR_ID);
    private static final NoteContent CONTENT = new NoteContent("Buy milk");
    private static final NoteCreatedAt CREATED_AT = new NoteCreatedAt(Instant.parse("2026-12-19T10:15:30.123Z"));
    private static final Note NOTE = new Note(NOTE_ID, CONTENT, CREATOR_ID, CREATED_AT);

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
    private DeleteNoteService deleteNoteService;

    @MockitoBean
    private IdGenerator idGenerator;

    @Test
    void listNotes() throws Exception {
        given(this.readNotesService.readByCreatorId(CREATOR_ID)).willReturn(List.of(NOTE));

        this.mockMvc.perform(get("/api/notes"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].id").value(TEST_NOTE_ID.toString()))
            .andExpect(jsonPath("$[0].content").value("Buy milk"));
    }

    @Test
    void getNoteNotFound() throws Exception {
        given(this.readNoteService.readById(NOTE_ID, CREATOR_ID)).willReturn(Optional.empty());

        this.mockMvc.perform(get("/api/notes/{noteId}", TEST_NOTE_ID))
            .andExpect(status().isNotFound());
    }

    @Test
    void addNoteSuccess() throws Exception {
        given(this.idGenerator.generateId()).willReturn(TEST_NOTE_ID);
        given(this.createNoteService.create(NOTE_ID, CONTENT, CREATOR_ID)).willReturn(NOTE);

        this.mockMvc.perform(post("/api/notes").contentType(MediaType.APPLICATION_JSON).content("{\"content\":\"Buy milk\"}"))
            .andExpect(status().isCreated())
            .andExpect(header().string("Location", "/api/notes/" + TEST_NOTE_ID))
            .andExpect(jsonPath("$.version").value(0));
    }

    @Test
    void addNoteWithoutContent() throws Exception {
        this.mockMvc.perform(post("/api/notes").contentType(MediaType.APPLICATION_JSON).content("{}"))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(this.createNoteService);
    }

    @Test
    void updateNoteOutdated() throws Exception {
        NoteId otherNoteId = new NoteId(OTHER_NOTE_ID);
        Note separateNote = new Note(otherNoteId, CONTENT, CREATOR_ID, CREATED_AT);
        given(this.updateNoteService.update(NOTE_ID, NoteVersion.INITIAL, CONTENT, CREATOR_ID)).willReturn(Optional.of(separateNote));

        this.mockMvc.perform(put("/api/notes/{noteId}", TEST_NOTE_ID).contentType(MediaType.APPLICATION_JSON).content("{\"version\":0,\"content\":\"Buy milk\"}"))
            .andExpect(status().isCreated())
            .andExpect(header().string("Location", "/api/notes/" + OTHER_NOTE_ID));
    }

    @Test
    void deleteNoteSuccess() throws Exception {
        given(this.deleteNoteService.delete(NOTE_ID, CREATOR_ID)).willReturn(Optional.of(NOTE));

        this.mockMvc.perform(delete("/api/notes/{noteId}", TEST_NOTE_ID))
            .andExpect(status().isNoContent());
    }

    @Test
    @WithAnonymousUser
    void notesNeedCredentials() throws Exception {
        this.mockMvc.perform(get("/api/notes"))
            .andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.code").value("login.error"));

        verifyNoInteractions(this.readNotesService);
    }
}
