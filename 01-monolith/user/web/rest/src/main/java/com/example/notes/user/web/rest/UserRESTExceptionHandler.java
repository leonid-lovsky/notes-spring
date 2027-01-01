package com.example.notes.user.web.rest;

import com.example.notes.core.web.rest.ProblemDetailFactory;
import com.example.notes.user.service.UsernameTakenException;
import com.example.notes.user.service.WrongPasswordException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(assignableTypes = UserRESTController.class)
class UserRESTExceptionHandler {

    private final ProblemDetailFactory problemDetailFactory;

    UserRESTExceptionHandler(ProblemDetailFactory problemDetailFactory) {
        this.problemDetailFactory = problemDetailFactory;
    }

    @ExceptionHandler(UsernameTakenException.class)
    ProblemDetail handleUsernameTakenException(UsernameTakenException exception) {
        String takenUsername = exception.username().value();
        return this.problemDetailFactory.create(HttpStatus.CONFLICT, "signup.username.taken", takenUsername);
    }

    @ExceptionHandler(WrongPasswordException.class)
    ProblemDetail handleWrongPasswordException() {
        return this.problemDetailFactory.create(HttpStatus.BAD_REQUEST, "password.wrong");
    }
}
