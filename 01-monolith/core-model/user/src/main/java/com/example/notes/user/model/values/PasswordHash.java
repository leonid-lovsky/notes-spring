package com.example.notes.user.model.values;

import com.example.notes.common.model.values.ValueObject;
import com.example.notes.validation.Rules;

public final class PasswordHash extends ValueObject<String> {

    public static final Rules<String> RULES = Rules.of(PasswordHash.class);

    public PasswordHash(String value) {
        super(value, RULES);
    }
}
