package com.example.notes.core.domain;

import java.util.List;

public class ValidationException extends RuntimeException {

    private final List<Integer> limits;

    public ValidationException(String messageKey, Integer... limits) {
        super(messageKey);
        this.limits = List.of(limits);
    }

    public List<Integer> limits() {
        return this.limits;
    }
}
