package com.example.notes.page;

import java.util.List;

public interface Page {

    Text title();

    List<Message> messages();
}
