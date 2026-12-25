package com.example.notes.web.thymeleaf;

import com.example.notes.common.validation.Rule;
import com.example.notes.common.validation.Rules;
import org.jspecify.annotations.Nullable;
import org.springframework.validation.BindingResult;

import java.util.List;
import java.util.Objects;

public final class FormRules {

    private FormRules() {

    }

    // the name of a rule is the key of its message
    public static void check(BindingResult bindingResult, String field, Rules rules, @Nullable String typedText) {
        String text = Objects.requireNonNullElse(typedText, "");
        List<Rule> brokenRules = rules.brokenBy(text);
        for (Rule rule : brokenRules) {
            Object[] messageArguments = rule.limits().toArray();
            bindingResult.rejectValue(field, rule.name(), messageArguments, rule.name());
        }
    }
}
