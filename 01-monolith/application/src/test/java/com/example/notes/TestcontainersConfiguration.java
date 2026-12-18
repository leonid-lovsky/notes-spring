package com.example.notes;

import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Profile;
import org.testcontainers.mongodb.MongoDBContainer;
import org.testcontainers.mysql.MySQLContainer;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

@TestConfiguration(proxyBeanMethods = false)
class TestcontainersConfiguration {

    private static final String MONGODB_CLASS = "org.springframework.data.mongodb.core.MongoTemplate";
    private static final String MONGODB_IMAGE = "mongo:8.0";
    private static final String JDBC_CLASS = "org.springframework.jdbc.core.JdbcTemplate";
    private static final String MYSQL_PROFILE = "mysql";
    private static final String MYSQL_IMAGE = "mysql:9.7";
    private static final String POSTGRES_PROFILE = "postgresql";
    private static final String POSTGRES_IMAGE = "postgres:18";

    @Bean
    @ServiceConnection
    @ConditionalOnClass(name = MONGODB_CLASS)
    MongoDBContainer mongoDBContainer() {
        DockerImageName mongoDBImage = DockerImageName.parse(MONGODB_IMAGE);
        return new MongoDBContainer(mongoDBImage);
    }

    @Bean
    @ServiceConnection
    @ConditionalOnClass(name = JDBC_CLASS)
    @Profile(MYSQL_PROFILE)
    MySQLContainer mysqlContainer() {
        DockerImageName mysqlImage = DockerImageName.parse(MYSQL_IMAGE);
        return new MySQLContainer(mysqlImage);
    }

    @Bean
    @ServiceConnection
    @ConditionalOnClass(name = JDBC_CLASS)
    @Profile(POSTGRES_PROFILE)
    PostgreSQLContainer postgresContainer() {
        DockerImageName postgresImage = DockerImageName.parse(POSTGRES_IMAGE);
        return new PostgreSQLContainer(postgresImage);
    }
}
