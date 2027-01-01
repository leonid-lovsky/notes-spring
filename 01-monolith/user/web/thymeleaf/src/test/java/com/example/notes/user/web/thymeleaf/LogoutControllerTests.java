package com.example.notes.user.web.thymeleaf;

import com.example.notes.user.service.ReadUserService;
import com.example.notes.core.web.thymeleaf.security.SecurityConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(LogoutController.class)
@Import(SecurityConfiguration.class)
class LogoutControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ReadUserService readUserService;

    @Test
    @WithMockUser("7f3c1d1e-5a55-4d0c-9b1e-2f6d3a8c4b10")
    void initLogoutForm() throws Exception {
        this.mockMvc.perform(get("/logout"))
            .andExpect(status().isOk())
            .andExpect(model().attributeExists("logoutForm"))
            .andExpect(view().name("users/logout"));
    }
}
