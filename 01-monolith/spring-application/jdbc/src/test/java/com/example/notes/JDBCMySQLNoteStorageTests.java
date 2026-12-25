package com.example.notes;

import com.example.notes.database.mysql.MySQLContainerConfiguration;
import com.example.notes.service.note.NoteStorageTests;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("database-mysql")
@Import(MySQLContainerConfiguration.class)
class JDBCMySQLNoteStorageTests extends NoteStorageTests {

}
