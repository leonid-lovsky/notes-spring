package com.example.notes.core.web.rest;

import com.example.notes.core.exception.ValidationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.Objects;

@RestControllerAdvice(annotations = RestController.class)
class RESTExceptionHandler extends ResponseEntityExceptionHandler {

    private final ProblemDetailFactory problemDetailFactory;

    RESTExceptionHandler(ProblemDetailFactory problemDetailFactory) {
        this.problemDetailFactory = problemDetailFactory;
    }

    @ExceptionHandler(ValidationException.class)
    ProblemDetail handleValidationException(ValidationException exception) {
        String messageKey = Objects.requireNonNull(exception.getMessage());
        return this.problemDetailFactory.create(HttpStatus.BAD_REQUEST, messageKey);
    }
}
