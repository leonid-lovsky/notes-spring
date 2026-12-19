package com.example.notes;

import com.example.notes.database.mongodb.MongoDBContainerConfiguration;
import com.example.notes.storage.StorageTests;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@SpringBootTest
@Import(MongoDBContainerConfiguration.class)
class MongoDBStorageTests extends StorageTests {

}
