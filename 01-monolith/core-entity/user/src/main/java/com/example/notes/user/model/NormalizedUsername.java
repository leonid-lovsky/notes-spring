package com.example.notes.user.model;

import com.example.notes.common.model.ValueObject;
import com.example.notes.validation.Rules;

import java.util.Locale;

public final class NormalizedUsername extends ValueObject<String> {

    public static final Rules<String> RULES = Rules.of(NormalizedUsername.class);

    public NormalizedUsername(String value) {
        String lowerCaseValue = value.toLowerCase(Locale.ROOT);
        super(lowerCaseValue, RULES);
    }
}
