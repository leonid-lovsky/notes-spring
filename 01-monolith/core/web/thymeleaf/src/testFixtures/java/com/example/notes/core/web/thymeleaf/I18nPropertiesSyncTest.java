package com.example.notes.core.web.thymeleaf;

import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PropertiesLoaderUtils;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.regex.Pattern;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.assertj.core.api.Assertions.assertThat;

public abstract class I18nPropertiesSyncTest {

    private static final Pattern TEXT_OF_AN_ELEMENT = Pattern.compile(">[^<>{}]*[^<>{}\\s][^<>{}]*<");

    @Test
    void checkNonInternationalizedStrings() throws IOException {
        Resource[] templates = new PathMatchingResourcePatternResolver().getResources("classpath*:templates/**/*.html");
        List<String> untranslatedLines = new ArrayList<>();

        for (Resource template : templates) {
            template.getContentAsString(UTF_8).lines()
                .filter(line -> TEXT_OF_AN_ELEMENT.matcher(line).find())
                .filter(line -> !line.contains("th:text"))
                .map(line -> template.getFilename() + ": " + line.strip())
                .forEach(untranslatedLines::add);
        }

        assertThat(templates).isNotEmpty();
        assertThat(untranslatedLines).isEmpty();
    }

    @Test
    void checkI18nPropertyFilesAreInSync() throws IOException {
        Resource englishFile = new ClassPathResource("messages/messages.properties");
        Resource russianFile = new ClassPathResource("messages/messages_ru.properties");

        Properties englishTexts = PropertiesLoaderUtils.loadProperties(englishFile);
        Properties russianTexts = PropertiesLoaderUtils.loadProperties(russianFile);

        assertThat(russianTexts.stringPropertyNames()).isEqualTo(englishTexts.stringPropertyNames());
    }
}
