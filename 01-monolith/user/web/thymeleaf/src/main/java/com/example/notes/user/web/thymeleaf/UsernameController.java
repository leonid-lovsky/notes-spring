package com.example.notes.user.web.thymeleaf;

import com.example.notes.user.domain.User;
import com.example.notes.user.domain.UserId;
import com.example.notes.user.domain.Username;
import com.example.notes.user.service.ReadUserService;
import com.example.notes.user.service.UpdateUsernameService;
import com.example.notes.user.service.UsernameTakenException;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.Objects;
import java.util.Optional;

@Controller
class UsernameController {

    private static final String VIEWS_USERNAME_FORM = "users/updateUsernameForm";

    private final ReadUserService readUserService;
    private final UpdateUsernameService updateUsernameService;

    public UsernameController(ReadUserService readUserService, UpdateUsernameService updateUsernameService) {
        this.readUserService = readUserService;
        this.updateUsernameService = updateUsernameService;
    }

    @InitBinder("usernameForm")
    public void initUsernameFormBinder(WebDataBinder dataBinder) {
        dataBinder.setValidator(new UsernameFormValidator());
        dataBinder.setAllowedFields("username");
    }

    @GetMapping("/account/username")
    public String initUpdateForm(Principal principal, Model model) {
        UserId userId = UserId.parse(principal.getName());
        User user = this.readUserService.readById(userId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        UsernameForm usernameForm = new UsernameForm();
        usernameForm.setUsername(user.username().value());
        model.addAttribute("usernameForm", usernameForm);
        return VIEWS_USERNAME_FORM;
    }

    @PostMapping("/account/username")
    public String processUpdateForm(@Valid UsernameForm usernameForm, BindingResult bindingResult, Principal principal, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return VIEWS_USERNAME_FORM;
        }
        UserId userId = UserId.parse(principal.getName());
        String typedUsername = Objects.requireNonNull(usernameForm.getUsername());
        Username username = new Username(typedUsername);
        try {
            Optional<User> updatedUser = this.updateUsernameService.update(userId, username);
            if (updatedUser.isEmpty()) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND);
            }
            redirectAttributes.addFlashAttribute("message", "account.username.updated");
            return "redirect:/account";
        } catch (UsernameTakenException exception) {
            Object[] messageArguments = {typedUsername};
            bindingResult.rejectValue("username", "signup.username.taken", messageArguments, exception.getMessage());
            return VIEWS_USERNAME_FORM;
        }
    }
}
