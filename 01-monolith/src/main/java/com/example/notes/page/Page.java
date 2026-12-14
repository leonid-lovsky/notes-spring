package com.example.notes.page;

import java.util.List;

public interface Page {

    Text title();

    default List<Message> messages() {
        return List.of();
    }
}
