package com.example.notes.web.thymeleaf.user;

import com.example.notes.user.model.values.Password;
import com.example.notes.user.model.values.Username;
import com.example.notes.user.service.CreateUserService;
import com.example.notes.user.service.ReadUserService;
import com.example.notes.user.service.UsernameTakenException;
import com.example.notes.web.thymeleaf.security.SecurityConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(SignUpController.class)
@Import(SecurityConfiguration.class)
class SignUpControllerTests {

    private static final Username USERNAME = new Username("Bob");
    private static final Password PASSWORD = new Password("correct horse");

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CreateUserService createUserService;

    @MockitoBean
    private ReadUserService readUserService;

    @Test
    void initCreationForm() throws Exception {
        this.mockMvc.perform(get("/signup"))
            .andExpect(status().isOk())
            .andExpect(model().attributeExists("signUpForm"))
            .andExpect(view().name("users/signup"));
    }

    @Test
    void processCreationFormSuccess() throws Exception {
        this.mockMvc.perform(post("/signup").with(csrf()).param("username", "Bob").param("password", "correct horse"))
            .andExpect(redirectedUrl("/login"))
            .andExpect(flash().attribute("message", "signup.success"));

        verify(this.createUserService).create(USERNAME, PASSWORD);
    }

    @Test
    void processCreationFormHasErrors() throws Exception {
        this.mockMvc.perform(post("/signup").with(csrf()).param("username", "-Bob"))
            .andExpect(status().isOk())
            .andExpect(model().attributeHasFieldErrorCode("signUpForm", "username", "username.first-letter"))
            .andExpect(model().attributeHasFieldErrors("signUpForm", "password"))
            .andExpect(view().name("users/signup"));

        verifyNoInteractions(this.createUserService);
    }

    @Test
    void processCreationFormUsernameTaken() throws Exception {
        given(this.createUserService.create(USERNAME, PASSWORD)).willThrow(new UsernameTakenException(USERNAME));

        this.mockMvc.perform(post("/signup").with(csrf()).param("username", "Bob").param("password", "correct horse"))
            .andExpect(status().isOk())
            .andExpect(model().attributeHasFieldErrorCode("signUpForm", "username", "signup.username.taken"))
            .andExpect(view().name("users/signup"));
    }

    @Test
    void processCreationFormWithoutToken() throws Exception {
        this.mockMvc.perform(post("/signup").param("username", "Bob").param("password", "correct horse"))
            .andExpect(status().isForbidden());

        verifyNoInteractions(this.createUserService);
    }
}
