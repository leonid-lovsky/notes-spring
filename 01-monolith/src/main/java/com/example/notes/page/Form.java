package com.example.notes.page;

import java.util.List;

public interface Form {

    List<FormField> fields();

    Text submit();
}
