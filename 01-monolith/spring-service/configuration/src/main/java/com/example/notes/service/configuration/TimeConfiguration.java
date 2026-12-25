package com.example.notes.service.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.InstantSource;
import java.time.ZoneOffset;

@Configuration(proxyBeanMethods = false)
class TimeConfiguration {

    @Bean
    InstantSource instantSource() {
        return Clock.tickMillis(ZoneOffset.UTC);
    }
}
