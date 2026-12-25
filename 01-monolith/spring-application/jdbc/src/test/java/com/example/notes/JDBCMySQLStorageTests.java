package com.example.notes;

import com.example.notes.database.mysql.MySQLContainerConfiguration;
import com.example.notes.storage.StorageTests;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("database-mysql")
@Import(MySQLContainerConfiguration.class)
class JDBCMySQLStorageTests extends StorageTests {

}
