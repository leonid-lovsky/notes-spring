package com.example.notes.core.domain;

public interface Entity<T extends AggregateRoot<T, ?>, ID extends Identifier> extends Identifiable<ID> {

}
