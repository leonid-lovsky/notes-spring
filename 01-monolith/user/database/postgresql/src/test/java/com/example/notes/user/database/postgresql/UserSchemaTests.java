package com.example.notes.user.database.postgresql;

import com.example.notes.core.database.postgresql.PostgreSQLContainerConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jdbc.test.autoconfigure.JdbcTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.jdbc.SqlMergeMode;
import org.springframework.test.context.transaction.AfterTransaction;
import org.springframework.test.context.transaction.BeforeTransaction;
import org.springframework.test.jdbc.JdbcTestUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@JdbcTest
@ActiveProfiles("database-postgresql")
@Import(PostgreSQLContainerConfiguration.class)
@Sql(statements = UserSchemaTests.BOB)
@SqlMergeMode(SqlMergeMode.MergeMode.MERGE)
class UserSchemaTests {

    static final String BOB = "insert into \"user\" (\"uuid\", \"version\", \"created_at\", \"updated_at\", \"username\", \"normalized_username\", \"password_hash\") values ('7f3c1d1e-5a55-4d0c-9b1e-2f6d3a8c4b10', 0, '2026-12-19 10:15:30.123', '2026-12-19 10:15:30.123', 'Bob', 'bob', 'hash')";

    private static final String ALICE = "insert into \"user\" (\"uuid\", \"version\", \"created_at\", \"updated_at\", \"username\", \"normalized_username\", \"password_hash\") values ('0b9d8f3a-2c46-4e57-8a1d-6c5e4f3b2a19', 0, '2026-12-19 10:15:30.123', '2026-12-19 10:15:30.123', 'Alice', 'alice', 'hash')";
    private static final String SAME_NAME = "insert into \"user\" (\"uuid\", \"version\", \"created_at\", \"updated_at\", \"username\", \"normalized_username\", \"password_hash\") values ('0b9d8f3a-2c46-4e57-8a1d-6c5e4f3b2a19', 0, '2026-12-19 10:15:30.123', '2026-12-19 10:15:30.123', 'BOB', 'bob', 'hash')";
    private static final String WITHOUT_A_NAME = "insert into \"user\" (\"uuid\", \"version\", \"created_at\", \"updated_at\", \"username\", \"normalized_username\", \"password_hash\") values ('0b9d8f3a-2c46-4e57-8a1d-6c5e4f3b2a19', 0, '2026-12-19 10:15:30.123', '2026-12-19 10:15:30.123', null, 'alice', 'hash')";
    private static final String USER = "\"user\"";

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeTransaction
    @AfterTransaction
    void nothingIsLeftBehind() {
        assertThat(JdbcTestUtils.countRowsInTable(this.jdbcTemplate, USER)).isZero();
    }

    @Test
    @Sql(statements = ALICE)
    void usersWithDifferentNamesAreStored() {
        assertThat(JdbcTestUtils.countRowsInTable(this.jdbcTemplate, USER)).isEqualTo(2);
    }

    @Test
    void lowercaseNameIsUnique() {
        assertThatThrownBy(() -> this.jdbcTemplate.update(SAME_NAME)).isInstanceOf(DuplicateKeyException.class);
    }

    @Test
    void nameIsRequired() {
        assertThatThrownBy(() -> this.jdbcTemplate.update(WITHOUT_A_NAME)).isInstanceOf(DataIntegrityViolationException.class);
    }
}
