package com.example.notes.core.service.spring;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.IdGenerator;
import org.springframework.util.JdkIdGenerator;

@Configuration(proxyBeanMethods = false)
class IdentifierConfiguration {

    @Bean
    IdGenerator idGenerator() {
        return new JdkIdGenerator();
    }
}
