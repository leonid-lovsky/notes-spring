package com.example.notes;

import com.example.notes.database.postgresql.PostgreSQLContainerConfiguration;
import com.example.notes.service.note.NoteStorageTests;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("database-postgresql")
@Import(PostgreSQLContainerConfiguration.class)
class JDBCPostgreSQLNoteStorageTests extends NoteStorageTests {

}
