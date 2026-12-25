package com.example.notes.validation;

import java.util.List;
import java.util.function.IntPredicate;
import java.util.function.Predicate;

public record Rule(String name, List<Integer> limits, Predicate<String> isKeptBy) {

    private Rule(String name, Predicate<String> isKeptBy) {
        this(name, List.of(), isKeptBy);
    }

    public static Rule required(String name) {
        return new Rule(name, text -> !text.isBlank());
    }

    public static Rule shortest(String name, int characters) {
        List<Integer> limits = List.of(characters);
        return new Rule(name, limits, text -> text.codePoints().count() >= characters);
    }

    public static Rule longest(String name, int characters) {
        List<Integer> limits = List.of(characters);
        return new Rule(name, limits, text -> text.codePoints().count() <= characters);
    }

    public static Rule onlyCharacters(String name, String allowed) {
        return new Rule(name, text -> text.chars().allMatch(character -> allowed.indexOf(character) >= 0));
    }

    public static Rule onlyText(String name) {
        IntPredicate hasCodeZero = character -> character == 0;
        IntPredicate isHalfOfCharacter = character -> Character.getType(character) == Character.SURROGATE;
        IntPredicate isNoText = hasCodeZero.or(isHalfOfCharacter);
        return new Rule(name, text -> text.codePoints().noneMatch(isNoText));
    }

    public static Rule startsWithOneOf(String name, String allowed) {
        return new Rule(name, text -> !text.isEmpty() && allowed.indexOf(text.charAt(0)) >= 0);
    }

    public static Rule doesNotEndWith(String name, String forbidden) {
        return new Rule(name, text -> !text.endsWith(forbidden));
    }

    public static Rule doesNotContain(String name, String forbidden) {
        return new Rule(name, text -> !text.contains(forbidden));
    }
}
