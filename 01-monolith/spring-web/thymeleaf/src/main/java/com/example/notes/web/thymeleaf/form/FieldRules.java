package com.example.notes.web.thymeleaf.form;

import com.example.notes.validation.Rule;
import com.example.notes.validation.Rules;
import org.springframework.validation.Errors;

import java.util.List;
import java.util.Objects;

public record FieldRules(String field, Rules rules) {

    public void check(Errors errors) {
        Object typedValue = errors.getFieldValue(this.field);
        String typedText = Objects.toString(typedValue, "");
        List<Rule> brokenRules = this.rules.brokenBy(typedText);
        for (Rule rule : brokenRules) {
            Object[] messageArguments = rule.limits().toArray();
            String messageKey = rule.name();
            errors.rejectValue(this.field, messageKey, messageArguments, messageKey);
        }
    }
}
