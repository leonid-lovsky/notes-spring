package com.example.notes.user.web.thymeleaf;

import com.example.notes.user.service.ReadUserService;
import com.example.notes.core.web.thymeleaf.security.SecurityConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(LoginController.class)
@Import(SecurityConfiguration.class)
class LoginControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ReadUserService readUserService;

    @Test
    void initLoginForm() throws Exception {
        this.mockMvc.perform(get("/login"))
            .andExpect(status().isOk())
            .andExpect(model().attributeExists("loginForm"))
            .andExpect(view().name("users/login"));
    }

    @Test
    void initLoginFormAfterSignUp() throws Exception {
        this.mockMvc.perform(get("/login").flashAttr("message", "signup.success"))
            .andExpect(status().isOk())
            .andExpect(content().string(containsString("Registration successful")));
    }

    @Test
    void initLoginFormInRussian() throws Exception {
        this.mockMvc.perform(get("/login").param("lang", "ru"))
            .andExpect(status().isOk())
            .andExpect(content().string(containsString("Имя пользователя")));
    }
}
