package com.example.notes.user.web.rest;

import com.example.notes.user.domain.Password;
import com.example.notes.user.domain.User;
import com.example.notes.user.domain.UserId;
import com.example.notes.user.domain.Username;
import com.example.notes.user.service.CreateUserService;
import com.example.notes.user.service.DeleteUserService;
import com.example.notes.user.service.ReadUserService;
import com.example.notes.user.service.UpdatePasswordService;
import com.example.notes.user.service.UpdateUsernameService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.net.URI;
import java.security.Principal;
import java.util.Optional;

@RestController
@RequestMapping("/api")
class UserRESTController {

    private static final URI CURRENT_USER = URI.create("/api/user");

    private final CreateUserService createUserService;
    private final ReadUserService readUserService;
    private final UpdateUsernameService updateUsernameService;
    private final UpdatePasswordService updatePasswordService;
    private final DeleteUserService deleteUserService;

    public UserRESTController(CreateUserService createUserService, ReadUserService readUserService, UpdateUsernameService updateUsernameService, UpdatePasswordService updatePasswordService, DeleteUserService deleteUserService) {
        this.createUserService = createUserService;
        this.readUserService = readUserService;
        this.updateUsernameService = updateUsernameService;
        this.updatePasswordService = updatePasswordService;
        this.deleteUserService = deleteUserService;
    }

    @PostMapping("/users")
    public ResponseEntity<UserResponse> addUser(@Valid @RequestBody CreateUserRequest request) {
        Username username = new Username(request.username());
        Password password = new Password(request.password());
        User user = this.createUserService.create(username, password);
        UserResponse response = UserResponse.from(user);
        return ResponseEntity.created(CURRENT_USER).body(response);
    }

    @GetMapping("/user")
    public UserResponse getUser(Principal principal) {
        UserId userId = UserId.parse(principal.getName());
        return this.readUserService.readById(userId)
            .map(UserResponse::from)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @PutMapping("/user/username")
    public UserResponse updateUsername(@Valid @RequestBody UpdateUsernameRequest request, Principal principal) {
        UserId userId = UserId.parse(principal.getName());
        Username username = new Username(request.username());
        return this.updateUsernameService.update(userId, username)
            .map(UserResponse::from)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @PutMapping("/user/password")
    public UserResponse updatePassword(@Valid @RequestBody UpdatePasswordRequest request, Principal principal) {
        UserId userId = UserId.parse(principal.getName());
        Password currentPassword = new Password(request.currentPassword());
        Password newPassword = new Password(request.newPassword());
        return this.updatePasswordService.update(userId, currentPassword, newPassword)
            .map(UserResponse::from)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @DeleteMapping("/user")
    public ResponseEntity<Void> deleteUser(Principal principal) {
        UserId userId = UserId.parse(principal.getName());
        Optional<User> deletedUser = this.deleteUserService.delete(userId);
        if (deletedUser.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return ResponseEntity.noContent().build();
    }
}
