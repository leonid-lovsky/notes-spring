package com.example.notes.storage.jdbc;

import com.example.notes.storage.StorageConstants;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.ReadingConverter;
import org.springframework.data.convert.WritingConverter;
import org.springframework.data.jdbc.core.convert.JdbcCustomConversions;
import org.springframework.data.jdbc.core.dialect.JdbcDialect;

import java.nio.ByteBuffer;
import java.util.List;
import java.util.UUID;

// MySQL has no type for a UUID: Hibernate converts it to binary(16) by itself, while Spring Data JDBC writes it as text
@Configuration(proxyBeanMethods = false)
@Profile(StorageConstants.MYSQL_PROFILE)
class MySQLJDBCConfiguration {

    @Bean
    JdbcCustomConversions jdbcCustomConversions(JdbcDialect dialect) {
        List<Converter<?, ?>> converters = List.of(new UUIDToBytesConverter(), new BytesToUUIDConverter());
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
}
