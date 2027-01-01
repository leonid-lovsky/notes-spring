package com.example.notes;

import com.example.notes.core.database.mysql.MySQLContainerConfiguration;
import com.example.notes.note.service.spring.NoteStorageTests;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("database-mysql")
@Import(MySQLContainerConfiguration.class)
class JDBCMySQLNoteStorageTests extends NoteStorageTests {

}
