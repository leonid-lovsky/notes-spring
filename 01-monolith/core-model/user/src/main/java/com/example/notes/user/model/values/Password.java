package com.example.notes.user.model.values;

import com.example.notes.validation.Characters;
import com.example.notes.validation.Rule;
import com.example.notes.validation.Rules;
import com.example.notes.user.model.constants.UserConstants;
import com.example.notes.common.model.values.ValueObject;

public final class Password extends ValueObject<String> {

    public static final Rules<String> RULES = Rules.of(
        Password.class,
        Rule.required("password.required"),
        Rule.shortest("password.too-short", UserConstants.PASSWORD_MIN_CHARACTERS),
        Rule.longest("password.too-long", UserConstants.PASSWORD_MAX_CHARACTERS),
        Rule.onlyCharacters("password.characters", Characters.LATIN_LETTERS + Characters.DIGITS + Characters.SPACE + Characters.SPECIAL_CHARACTERS)
    );

    public Password(String value) {
        super(value, RULES);
    }
}
