package com.example.notes.core.web.rest;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.io.OutputStream;

@Component
public class ProblemDetailAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private static final String BASIC = "Basic realm=\"notes\"";

    private final ProblemDetailFactory problemDetailFactory;
    private final JsonMapper jsonMapper;

    ProblemDetailAuthenticationEntryPoint(ProblemDetailFactory problemDetailFactory, JsonMapper jsonMapper) {
        this.problemDetailFactory = problemDetailFactory;
        this.jsonMapper = jsonMapper;
    }

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException exception) throws IOException {
        ProblemDetail problemDetail = this.problemDetailFactory.create(HttpStatus.UNAUTHORIZED, "login.error");
        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        response.setHeader(HttpHeaders.WWW_AUTHENTICATE, BASIC);
        response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
        OutputStream body = response.getOutputStream();
        this.jsonMapper.writeValue(body, problemDetail);
    }
}
