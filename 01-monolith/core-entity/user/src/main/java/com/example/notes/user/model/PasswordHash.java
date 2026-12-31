package com.example.notes.user.model;

import com.example.notes.common.model.ValueObject;
import com.example.notes.validation.Rules;

public final class PasswordHash extends ValueObject<String> {

    public static final Rules<String> RULES = Rules.of(PasswordHash.class);

    public PasswordHash(String value) {
        super(value, RULES);
    }
}
