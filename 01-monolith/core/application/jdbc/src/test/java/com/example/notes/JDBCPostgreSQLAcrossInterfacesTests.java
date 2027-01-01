package com.example.notes;

import com.example.notes.core.database.postgresql.PostgreSQLContainerConfiguration;
import com.example.notes.core.web.rest.AcrossInterfacesTests;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("database-postgresql")
@Import(PostgreSQLContainerConfiguration.class)
class JDBCPostgreSQLAcrossInterfacesTests extends AcrossInterfacesTests {

}
