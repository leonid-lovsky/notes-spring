package com.example.notes.common.model;

public interface Identifiable<ID extends Identifier> {

    ID getId();
}
