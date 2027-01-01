package com.example.notes;

import com.example.notes.core.database.mongodb.MongoDBContainerConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("database-mongodb")
@Import(MongoDBContainerConfiguration.class)
@ExtendWith(OutputCaptureExtension.class)
class MongoDBMockEnvironmentTests {

    private static final String PASSWORD = "correct horse";
    private static final String OTHER_PASSWORD = "wrong horse";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MockMvcTester mockMvcTester;

    private String username;

    @BeforeEach
    void signUp() {
        String uniquePart = UUID.randomUUID().toString().substring(0, 8);
        this.username = "Bob-" + uniquePart;
        String requestBody = "{\"username\":\"%s\",\"password\":\"%s\"}".formatted(this.username, PASSWORD);
        assertThat(this.mockMvcTester.post().uri("/api/users").contentType(MediaType.APPLICATION_JSON).content(requestBody)).hasStatus(HttpStatus.CREATED);
    }

    @Test
    void userSignsInAndOut() throws Exception {
        MvcResult signIn = this.mockMvc.perform(formLogin().user(this.username).password(PASSWORD))
            .andExpect(authenticated())
            .andReturn();
        MockHttpSession session = (MockHttpSession) signIn.getRequest().getSession();

        this.mockMvc.perform(post("/logout").session(session).with(csrf()))
            .andExpect(unauthenticated())
            .andExpect(redirectedUrl("/login?logout"));
    }

    @Test
    void wrongPasswordIsRefused() throws Exception {
        this.mockMvc.perform(formLogin().user(this.username).password(OTHER_PASSWORD))
            .andExpect(unauthenticated())
            .andExpect(redirectedUrl("/login?error"));
    }

    @Test
    void credentialsAreTakenByTheAPIAndNotByThePages() {
        assertThat(this.mockMvcTester.get().uri("/api/user").with(httpBasic(this.username, PASSWORD)))
            .hasStatusOk()
            .bodyJson().extractingPath("$.username").isEqualTo(this.username);
        assertThat(this.mockMvcTester.get().uri("/notes").with(httpBasic(this.username, PASSWORD))).hasStatus3xxRedirection();
    }

    @Test
    void formWithoutTheTokenIsForbidden() {
        assertThat(this.mockMvcTester.post().uri("/signup")).hasStatus(HttpStatus.FORBIDDEN);
    }

    @Test
    void passwordIsNeverLogged(CapturedOutput output) throws Exception {
        this.mockMvc.perform(formLogin().user(this.username).password(PASSWORD));
        this.mockMvc.perform(formLogin().user(this.username).password(OTHER_PASSWORD));

        assertThat(output).doesNotContain(PASSWORD).doesNotContain(OTHER_PASSWORD);
    }
}
