package com.example.notes.core.web.rest;

import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.stereotype.Component;

import java.util.Locale;
import java.util.Objects;

@Component
public class ProblemDetailFactory {

    private static final String CODE = "code";

    private final MessageSource messageSource;

    public ProblemDetailFactory(MessageSource messageSource) {
        this.messageSource = messageSource;
    }

    public ProblemDetail create(HttpStatus status, String code, Object... messageArguments) {
        String message = this.messageSource.getMessage(code, messageArguments, code, Locale.ENGLISH);
        String detail = Objects.requireNonNull(message);
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(status, detail);
        problemDetail.setProperty(CODE, code);
        return problemDetail;
    }
}
