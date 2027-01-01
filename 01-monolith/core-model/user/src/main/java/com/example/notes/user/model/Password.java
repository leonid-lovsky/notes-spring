package com.example.notes.user.model;

import com.example.notes.validation.Characters;
import com.example.notes.validation.Rule;
import com.example.notes.validation.Rules;
import com.example.notes.common.model.ValueObject;

import java.util.Objects;

public record Password(String value) implements ValueObject {

    public static final Rules<String> RULES = Rules.of(
        Password.class,
        Rule.required("password.required"),
        Rule.shortest("password.too-short", UserConstants.PASSWORD_MIN_CHARACTERS),
        Rule.longest("password.too-long", UserConstants.PASSWORD_MAX_CHARACTERS),
        Rule.onlyCharacters("password.characters", Characters.LATIN_LETTERS + Characters.DIGITS + Characters.SPACE + Characters.SPECIAL_CHARACTERS)
    );

    public Password {
        Objects.requireNonNull(value, UserConstants.VALUE_NULL_MESSAGE);
        RULES.require(value);
    }

    @Override
    public String toString() {
        return UserConstants.HIDDEN_PASSWORD;
    }
}
