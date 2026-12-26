package com.example.notes.user.model.values;

import com.example.notes.user.model.constants.UserConstants;
import com.example.notes.common.model.values.ValueObject;
import com.example.notes.validation.Rules;

public final class PasswordHash extends ValueObject<String> {

    public static final Rules<String> RULES = Rules.of();

    public PasswordHash(String value) {
        super(value, RULES);
    }

    @Override
    public String toString() {
        return UserConstants.HIDDEN_PASSWORD_HASH;
    }
}
