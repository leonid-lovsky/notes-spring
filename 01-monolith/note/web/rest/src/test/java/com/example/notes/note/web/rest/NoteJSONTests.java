package com.example.notes.note.web.rest;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.json.JsonTest;
import org.springframework.boot.test.json.JacksonTester;
import org.springframework.boot.test.json.JsonContent;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@JsonTest
class NoteJSONTests {

    private static final UUID NOTE_ID = UUID.fromString("0b9d8f3a-2c46-4e57-8a1d-6c5e4f3b2a19");
    private static final Instant CREATED_AT = Instant.parse("2026-12-19T10:15:30.123Z");

    @Autowired
    private JacksonTester<NoteResponse> responses;

    @Autowired
    private JacksonTester<UpdateNoteRequest> requests;

    @Test
    void responseIsWritten() throws Exception {
        NoteResponse response = new NoteResponse(NOTE_ID, 0L, "Купить молоко 😀", CREATED_AT, CREATED_AT);

        JsonContent<NoteResponse> json = this.responses.write(response);

        assertThat(json).isStrictlyEqualToJson("""
            {
                "id": "0b9d8f3a-2c46-4e57-8a1d-6c5e4f3b2a19",
                "version": 0,
                "content": "Купить молоко 😀",
                "createdAt": "2026-12-19T10:15:30.123Z",
                "updatedAt": "2026-12-19T10:15:30.123Z"
            }
            """);
    }

    @Test
    void requestIsRead() throws Exception {
        UpdateNoteRequest expected = new UpdateNoteRequest(3L, "Buy milk");

        assertThat(this.requests.parse("{\"version\":3,\"content\":\"Buy milk\"}")).isEqualTo(expected);
    }
}
