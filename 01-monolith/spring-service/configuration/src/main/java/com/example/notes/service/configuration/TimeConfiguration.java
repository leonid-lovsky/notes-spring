package com.example.notes.service.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.InstantSource;
import java.time.ZoneOffset;

@Configuration(proxyBeanMethods = false)
class TimeConfiguration {

    // milliseconds are the precision that every store keeps, so a stored date equals the one in memory
    @Bean
    InstantSource instantSource() {
        return Clock.tickMillis(ZoneOffset.UTC);
    }
}
