package com.example.notes.web.thymeleaf.system;

import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PropertiesLoaderUtils;

import java.io.IOException;
import java.util.Properties;

import static org.assertj.core.api.Assertions.assertThat;

class I18nPropertiesSyncTests {

    @Test
    void checkI18nPropertyFilesAreInSync() throws IOException {
        Resource englishFile = new ClassPathResource("messages/messages.properties");
        Resource russianFile = new ClassPathResource("messages/messages_ru.properties");

        Properties englishTexts = PropertiesLoaderUtils.loadProperties(englishFile);
        Properties russianTexts = PropertiesLoaderUtils.loadProperties(russianFile);

        assertThat(russianTexts.stringPropertyNames()).isEqualTo(englishTexts.stringPropertyNames());
    }
}
