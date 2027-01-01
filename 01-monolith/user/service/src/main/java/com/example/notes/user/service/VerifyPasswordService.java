package com.example.notes.user.service;

import com.example.notes.user.domain.Password;
import com.example.notes.user.domain.UserId;

public interface VerifyPasswordService {

    boolean verify(UserId id, Password password);
}
