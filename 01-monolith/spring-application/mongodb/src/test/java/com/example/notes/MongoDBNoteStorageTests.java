package com.example.notes;

import com.example.notes.database.mongodb.MongoDBContainerConfiguration;
import com.example.notes.service.note.NoteStorageTests;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("database-mongodb")
@Import(MongoDBContainerConfiguration.class)
class MongoDBNoteStorageTests extends NoteStorageTests {

}
