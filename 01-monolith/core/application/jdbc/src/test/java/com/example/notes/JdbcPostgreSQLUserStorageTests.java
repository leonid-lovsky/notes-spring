package com.example.notes;

import com.example.notes.core.database.postgresql.PostgreSQLContainerConfiguration;
import com.example.notes.user.service.spring.UserStorageTests;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("database-postgresql")
@Import(PostgreSQLContainerConfiguration.class)
class JdbcPostgreSQLUserStorageTests extends UserStorageTests {

}
