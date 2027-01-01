package com.example.notes.core.web.thymeleaf.system;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.junit.jupiter.web.SpringJUnitWebConfig;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.servlet.i18n.SessionLocaleResolver;

import java.util.Locale;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.request;

@SpringJUnitWebConfig({WebMvcTestConfiguration.class, WebConfiguration.class, WelcomeController.class})
class WebConfigurationTests {

    private MockMvc mockMvc;

    @BeforeEach
    void buildMockMvc(WebApplicationContext context) {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @Test
    void chosenLanguageStandsInTheSession() throws Exception {
        Locale russian = Locale.forLanguageTag("ru");
        MockHttpSession session = new MockHttpSession();

        this.mockMvc.perform(get("/").param("lang", "ru").session(session))
            .andExpect(request().sessionAttribute(SessionLocaleResolver.LOCALE_SESSION_ATTRIBUTE_NAME, russian));
    }
}
