package com.example.notes.user.model.values;

import com.example.notes.validation.Characters;
import com.example.notes.validation.Rule;
import com.example.notes.validation.Rules;
import com.example.notes.user.model.constants.UserConstants;
import com.example.notes.common.model.values.ValueObject;

public final class Username extends ValueObject<String> {

    public static final Rules<String> RULES = Rules.of(
        Username.class,
        Rule.required("username.required"),
        Rule.longest("username.too-long", UserConstants.USERNAME_MAX_CHARACTERS),
        Rule.onlyCharacters("username.characters", Characters.LATIN_LETTERS + Characters.DIGITS + Characters.HYPHEN),
        Rule.startsWithOneOf("username.first-letter", Characters.LATIN_LETTERS),
        Rule.doesNotContain("username.double-hyphen", Characters.HYPHEN + Characters.HYPHEN),
        Rule.doesNotEndWith("username.last-hyphen", Characters.HYPHEN)
    );

    public Username(String value) {
        super(value, RULES);
    }

    public NormalizedUsername normalized() {
        return new NormalizedUsername(this.value());
    }
}
