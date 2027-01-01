package com.example.notes.common.model;

public interface Entity<T extends AggregateRoot<T, ?>, ID extends Identifier> extends Identifiable<ID> {

}
