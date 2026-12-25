package com.example.notes.user.model.value;

import com.example.notes.validation.Characters;
import com.example.notes.validation.Rule;
import com.example.notes.validation.Rules;
import com.example.notes.user.model.constant.UserConstants;

public record Password(String value) {

    public static final Rules RULES = Rules.of(
        Rule.required("password.required"),
        Rule.shortest("password.too-short", UserConstants.PASSWORD_MIN_LENGTH),
        Rule.longest("password.too-long", UserConstants.PASSWORD_MAX_LENGTH),
        Rule.onlyCharacters("password.characters", Characters.LATIN_LETTERS + Characters.DIGITS + Characters.SPACE + Characters.SPECIAL_CHARACTERS)
    );

    public Password {
        RULES.require(value);
    }

    @Override
    public String toString() {
        return UserConstants.HIDDEN_PASSWORD;
    }
}
