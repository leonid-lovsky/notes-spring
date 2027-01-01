package com.example.notes.core.domain;

public interface Identifiable<ID extends Identifier> {

    ID getId();
}
