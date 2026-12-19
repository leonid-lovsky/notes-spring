package com.example.notes;

import com.example.notes.database.postgresql.PostgreSQLContainerConfiguration;
import com.example.notes.storage.StorageTests;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@SpringBootTest
@Import(PostgreSQLContainerConfiguration.class)
class JDBCPostgreSQLStorageTests extends StorageTests {

}
