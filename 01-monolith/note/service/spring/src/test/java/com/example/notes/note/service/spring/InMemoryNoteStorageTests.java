package com.example.notes.note.service.spring;

import org.springframework.test.context.bean.override.convention.TestBean;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.util.JdkIdGenerator;

import java.time.InstantSource;

@SpringJUnitConfig({InMemoryNoteStorage.class, SpringReadNoteService.class, SpringCreateNoteService.class, SpringCreateNoteWithNewIdService.class, SpringUpdateNoteService.class, SpringDeleteNoteService.class, JdkIdGenerator.class})
class InMemoryNoteStorageTests extends NoteStorageTests {

    @TestBean
    @SuppressWarnings({"NullAway.Init", "unused"})
    private InstantSource instantSource;

    static InstantSource instantSource() {
        return InstantSource.system();
    }
}
