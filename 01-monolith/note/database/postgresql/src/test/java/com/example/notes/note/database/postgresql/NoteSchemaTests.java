package com.example.notes.note.database.postgresql;

import com.example.notes.core.database.postgresql.PostgreSQLContainerConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jdbc.test.autoconfigure.JdbcTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@JdbcTest
@ActiveProfiles("database-postgresql")
@Import(PostgreSQLContainerConfiguration.class)
@Sql(statements = NoteSchemaTests.NOTE)
class NoteSchemaTests {

    static final String NOTE = "insert into \"note\" (\"uuid\", \"version\", \"created_at\", \"updated_at\", \"content\", \"creator_uuid\") values ('0b9d8f3a-2c46-4e57-8a1d-6c5e4f3b2a19', 0, '2026-12-19 10:15:30.123', '2026-12-19 10:15:30.123', 'Buy milk', '7f3c1d1e-5a55-4d0c-9b1e-2f6d3a8c4b10')";

    private static final String WITHOUT_A_CREATOR = "insert into \"note\" (\"uuid\", \"version\", \"created_at\", \"updated_at\", \"content\", \"creator_uuid\") values ('7f3c1d1e-5a55-4d0c-9b1e-2f6d3a8c4b10', 0, '2026-12-19 10:15:30.123', '2026-12-19 10:15:30.123', 'Buy milk', null)";
    private static final String NEW_CONTENT = "update \"note\" set \"content\" = ?";
    private static final String CONTENT = "select \"content\" from \"note\"";
    private static final int LETTERS_OF_A_LONG_DOCUMENT = 300_000;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void longTextIsStoredWhole() {
        String longText = "😀".repeat(LETTERS_OF_A_LONG_DOCUMENT);

        this.jdbcTemplate.update(NEW_CONTENT, longText);

        assertThat(this.jdbcTemplate.queryForObject(CONTENT, String.class)).isEqualTo(longText);
    }

    @Test
    void creatorIsRequired() {
        assertThatThrownBy(() -> this.jdbcTemplate.update(WITHOUT_A_CREATOR)).isInstanceOf(DataIntegrityViolationException.class);
    }
}
