package com.example.notes.web.thymeleaf.form;

import com.example.notes.validation.Rule;
import com.example.notes.validation.Rules;
import org.jspecify.annotations.Nullable;
import org.springframework.validation.BindingResult;

import java.util.List;
import java.util.Objects;

public final class FormRules {

    private FormRules() {

    }

    public static void check(BindingResult bindingResult, String field, Rules rules, @Nullable String typedText) {
        String text = Objects.requireNonNullElse(typedText, "");
        List<Rule> brokenRules = rules.brokenBy(text);
        for (Rule rule : brokenRules) {
            Object[] messageArguments = rule.limits().toArray();
            String messageKey = rule.name();
            bindingResult.rejectValue(field, messageKey, messageArguments, messageKey);
        }
    }
}
