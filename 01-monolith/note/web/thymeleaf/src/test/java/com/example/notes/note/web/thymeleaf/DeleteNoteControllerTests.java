package com.example.notes.note.web.thymeleaf;

import com.example.notes.core.web.thymeleaf.security.SecurityConfiguration;
import com.example.notes.note.domain.Note;
import com.example.notes.note.domain.NoteContent;
import com.example.notes.note.domain.NoteCreatedAt;
import com.example.notes.note.domain.NoteCreatorId;
import com.example.notes.note.domain.NoteId;
import com.example.notes.note.service.DeleteNoteService;
import com.example.notes.note.service.ReadNoteService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.BDDMockito.given;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(DeleteNoteController.class)
@Import(SecurityConfiguration.class)
@WithMockUser(DeleteNoteControllerTests.TEST_CREATOR_ID)
class DeleteNoteControllerTests {

    static final String TEST_CREATOR_ID = "7f3c1d1e-5a55-4d0c-9b1e-2f6d3a8c4b10";

    private static final UUID TEST_NOTE_ID = UUID.fromString("0b9d8f3a-2c46-4e57-8a1d-6c5e4f3b2a19");
    private static final NoteId NOTE_ID = new NoteId(TEST_NOTE_ID);
    private static final NoteCreatorId CREATOR_ID = NoteCreatorId.parse(TEST_CREATOR_ID);
    private static final NoteCreatedAt CREATED_AT = new NoteCreatedAt(Instant.parse("2026-12-19T10:15:30.123Z"));
    private static final Note NOTE = new Note(NOTE_ID, new NoteContent("Buy milk"), CREATOR_ID, CREATED_AT);

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ReadNoteService readNoteService;

    @MockitoBean
    private DeleteNoteService deleteNoteService;

    @Test
    void initDeleteForm() throws Exception {
        given(this.readNoteService.readById(NOTE_ID, CREATOR_ID)).willReturn(Optional.of(NOTE));

        this.mockMvc.perform(get("/notes/{noteId}/delete", TEST_NOTE_ID))
            .andExpect(status().isOk())
            .andExpect(view().name("notes/deleteNote"))
            .andExpect(content().string(containsString("Buy milk")));
    }

    @Test
    void initDeleteFormNotFound() throws Exception {
        given(this.readNoteService.readById(NOTE_ID, CREATOR_ID)).willReturn(Optional.empty());

        this.mockMvc.perform(get("/notes/{noteId}/delete", TEST_NOTE_ID))
            .andExpect(status().isNotFound());
    }

    @Test
    void processDeleteFormSuccess() throws Exception {
        given(this.deleteNoteService.delete(NOTE_ID, CREATOR_ID)).willReturn(Optional.of(NOTE));

        this.mockMvc.perform(post("/notes/{noteId}/delete", TEST_NOTE_ID).with(csrf()))
            .andExpect(redirectedUrl("/notes"))
            .andExpect(flash().attribute("message", "note.deleted"));
    }

    @Test
    void processDeleteFormNotFound() throws Exception {
        given(this.deleteNoteService.delete(NOTE_ID, CREATOR_ID)).willReturn(Optional.empty());

        this.mockMvc.perform(post("/notes/{noteId}/delete", TEST_NOTE_ID).with(csrf()))
            .andExpect(status().isNotFound());
    }
}
