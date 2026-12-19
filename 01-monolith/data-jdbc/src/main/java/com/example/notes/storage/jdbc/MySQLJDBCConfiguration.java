package com.example.notes.storage.jdbc;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.ReadingConverter;
import org.springframework.data.convert.WritingConverter;
import org.springframework.data.jdbc.core.convert.JdbcCustomConversions;
import org.springframework.data.jdbc.core.dialect.JdbcDialect;

import java.nio.ByteBuffer;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

// MySQL has no type for a UUID, and its datetime has no time zone: Hibernate handles both by itself,
// while Spring Data JDBC writes a UUID as text and reads a datetime in the time zone of the JVM
@Configuration(proxyBeanMethods = false)
@Profile(JDBCConstants.MYSQL_PROFILE)
class MySQLJDBCConfiguration {

    @Bean
    JdbcCustomConversions jdbcCustomConversions(JdbcDialect dialect) {
        List<Converter<?, ?>> converters = List.of(
            new UUIDToBytesConverter(), new BytesToUUIDConverter(),
            new InstantToUTCConverter(), new UTCToInstantConverter()
        );
        return JdbcCustomConversions.of(dialect, converters);
    }

    @WritingConverter
    static class UUIDToBytesConverter implements Converter<UUID, byte[]> {

        @Override
        public byte[] convert(UUID uuid) {
            ByteBuffer buffer = ByteBuffer.allocate(2 * Long.BYTES);
            buffer.putLong(uuid.getMostSignificantBits());
            buffer.putLong(uuid.getLeastSignificantBits());
            return buffer.array();
        }
    }

    @ReadingConverter
    static class BytesToUUIDConverter implements Converter<byte[], UUID> {

        @Override
        public UUID convert(byte[] bytes) {
            ByteBuffer buffer = ByteBuffer.wrap(bytes);
            long mostSignificantBits = buffer.getLong();
            long leastSignificantBits = buffer.getLong();
            return new UUID(mostSignificantBits, leastSignificantBits);
        }
    }

    @WritingConverter
    static class InstantToUTCConverter implements Converter<Instant, LocalDateTime> {

        @Override
        public LocalDateTime convert(Instant instant) {
            return LocalDateTime.ofInstant(instant, ZoneOffset.UTC);
        }
    }

    @ReadingConverter
    static class UTCToInstantConverter implements Converter<LocalDateTime, Instant> {

        @Override
        public Instant convert(LocalDateTime dateTime) {
            return dateTime.toInstant(ZoneOffset.UTC);
        }
    }
}
