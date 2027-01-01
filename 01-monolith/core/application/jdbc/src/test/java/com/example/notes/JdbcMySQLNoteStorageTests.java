package com.example.notes;

import com.example.notes.core.database.mysql.MySQLContainerConfiguration;
import com.example.notes.note.service.spring.NoteStorageTests;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("database-mysql")
@Import(MySQLContainerConfiguration.class)
class JdbcMySQLNoteStorageTests extends NoteStorageTests {

}
