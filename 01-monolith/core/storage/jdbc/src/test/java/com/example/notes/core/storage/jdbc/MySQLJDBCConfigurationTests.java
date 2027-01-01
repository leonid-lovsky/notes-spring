package com.example.notes.core.storage.jdbc;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.data.jdbc.core.convert.JdbcCustomConversions;
import org.springframework.data.jdbc.core.dialect.JdbcDialect;
import org.springframework.data.jdbc.core.dialect.JdbcMySqlDialect;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class MySQLJDBCConfigurationTests {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
        .withBean(JdbcDialect.class, () -> JdbcMySqlDialect.INSTANCE)
        .withUserConfiguration(MySQLJDBCConfiguration.class);

    @Test
    void convertersServeMySQL() {
        this.contextRunner.withPropertyValues("spring.profiles.active=database-mysql").run(context -> {
            JdbcCustomConversions conversions = context.getBean(JdbcCustomConversions.class);

            assertThat(conversions.hasCustomWriteTarget(UUID.class)).isTrue();
            assertThat(conversions.hasCustomWriteTarget(Instant.class)).isTrue();
        });
    }

    @Test
    void convertersAreAbsentWithPostgreSQL() {
        this.contextRunner.withPropertyValues("spring.profiles.active=database-postgresql")
            .run(context -> assertThat(context).doesNotHaveBean(JdbcCustomConversions.class));
    }
}
