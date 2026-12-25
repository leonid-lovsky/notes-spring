package com.example.notes.web.thymeleaf.system;

import com.example.notes.user.service.ReadUserService;
import com.example.notes.web.thymeleaf.security.SecurityConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Locale;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(WelcomeController.class)
@Import(SecurityConfiguration.class)
class WelcomeControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ReadUserService readUserService;

    @Test
    void welcome() throws Exception {
        this.mockMvc.perform(get("/"))
            .andExpect(status().isOk())
            .andExpect(view().name("welcome"));
    }

    @Test
    void languageOfTheBrowserIsNotUsed() throws Exception {
        this.mockMvc.perform(get("/").locale(Locale.forLanguageTag("ru")))
            .andExpect(content().string(containsString("Welcome")));
    }

    @Test
    void chosenLanguageIsKeptInTheSession() throws Exception {
        MockHttpSession session = new MockHttpSession();

        this.mockMvc.perform(get("/").param("lang", "ru").session(session))
            .andExpect(content().string(containsString("Добро пожаловать")));
        this.mockMvc.perform(get("/").session(session))
            .andExpect(content().string(containsString("Добро пожаловать")));
    }
}
