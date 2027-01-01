package com.example.notes.core.web.rest;

import org.junit.jupiter.api.Test;
import org.springframework.context.support.StaticMessageSource;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.BadCredentialsException;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThat;

class ProblemDetailAuthenticationEntryPointTests {

    @Test
    void refusalNamesTheSchemeAndNotTheCause() throws IOException {
        StaticMessageSource messageSource = new StaticMessageSource();
        messageSource.addMessage("login.error", Locale.ENGLISH, "Could not sign in");
        ProblemDetailFactory problemDetailFactory = new ProblemDetailFactory(messageSource);
        JsonMapper jsonMapper = new JsonMapper();
        ProblemDetailAuthenticationEntryPoint entryPoint = new ProblemDetailAuthenticationEntryPoint(problemDetailFactory, jsonMapper);
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/notes");
        MockHttpServletResponse response = new MockHttpServletResponse();
        BadCredentialsException exception = new BadCredentialsException("no such user");

        entryPoint.commence(request, response, exception);

        assertThat(response.getStatus()).isEqualTo(401);
        assertThat(response.getHeader("WWW-Authenticate")).isEqualTo("Basic realm=\"notes\"");
        assertThat(response.getContentAsString()).contains("login.error").doesNotContain("no such user");
    }
}
