package com.example.notes.web.thymeleaf.system;

import com.example.notes.user.service.ReadUserService;
import com.example.notes.web.thymeleaf.security.SecurityConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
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
}
