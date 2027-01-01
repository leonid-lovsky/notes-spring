package com.example.notes.user.storage;

import com.example.notes.user.domain.UserId;

public interface DeleteUserStorage {

    void delete(UserId id);
}
