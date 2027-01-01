package com.example.notes.user.web.thymeleaf;

import com.example.notes.user.domain.Password;
import com.example.notes.user.domain.User;
import com.example.notes.user.domain.UserId;
import com.example.notes.user.service.UpdatePasswordService;
import com.example.notes.user.service.WrongPasswordException;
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
class PasswordController {

    private static final String VIEWS_PASSWORD_FORM = "users/updatePasswordForm";

    private final UpdatePasswordService updatePasswordService;

    public PasswordController(UpdatePasswordService updatePasswordService) {
        this.updatePasswordService = updatePasswordService;
    }

    @InitBinder("passwordForm")
    public void initPasswordFormBinder(WebDataBinder dataBinder) {
        dataBinder.setValidator(new PasswordFormValidator());
        dataBinder.setAllowedFields("currentPassword", "newPassword");
    }

    @GetMapping("/account/password")
    public String initUpdateForm(Model model) {
        PasswordForm passwordForm = new PasswordForm();
        model.addAttribute("passwordForm", passwordForm);
        return VIEWS_PASSWORD_FORM;
    }

    @PostMapping("/account/password")
    public String processUpdateForm(@Valid PasswordForm passwordForm, BindingResult bindingResult, Principal principal, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return VIEWS_PASSWORD_FORM;
        }
        UserId userId = UserId.parse(principal.getName());
        String typedCurrentPassword = Objects.requireNonNull(passwordForm.getCurrentPassword());
        Password currentPassword = new Password(typedCurrentPassword);
        String typedNewPassword = Objects.requireNonNull(passwordForm.getNewPassword());
        Password newPassword = new Password(typedNewPassword);
        try {
            Optional<User> updatedUser = this.updatePasswordService.update(userId, currentPassword, newPassword);
            if (updatedUser.isEmpty()) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND);
            }
            redirectAttributes.addFlashAttribute("message", "account.password.updated");
            return "redirect:/account";
        } catch (WrongPasswordException exception) {
            bindingResult.rejectValue("currentPassword", "password.wrong", "The current password is wrong");
            return VIEWS_PASSWORD_FORM;
        }
    }
}
