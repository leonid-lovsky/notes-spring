package com.example.notes.user.web.thymeleaf;

import com.example.notes.user.domain.Password;
import com.example.notes.user.domain.UserId;
import com.example.notes.user.service.DeleteUserService;
import com.example.notes.user.service.VerifyPasswordService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.Objects;

@Controller
class DeleteAccountController {

    private static final String VIEWS_DELETE_ACCOUNT_FORM = "users/deleteAccount";

    private final VerifyPasswordService verifyPasswordService;
    private final DeleteUserService deleteUserService;

    public DeleteAccountController(VerifyPasswordService verifyPasswordService, DeleteUserService deleteUserService) {
        this.verifyPasswordService = verifyPasswordService;
        this.deleteUserService = deleteUserService;
    }

    @InitBinder("deleteAccountForm")
    public void initDeleteAccountFormBinder(WebDataBinder dataBinder) {
        dataBinder.setValidator(new DeleteAccountFormValidator());
        dataBinder.setAllowedFields("password");
    }

    @GetMapping("/account/delete")
    public String initDeleteForm(Model model) {
        DeleteAccountForm deleteAccountForm = new DeleteAccountForm();
        model.addAttribute("deleteAccountForm", deleteAccountForm);
        return VIEWS_DELETE_ACCOUNT_FORM;
    }

    @PostMapping("/account/delete")
    public String processDeleteForm(@Valid DeleteAccountForm deleteAccountForm, BindingResult bindingResult, Principal principal, HttpServletRequest request, RedirectAttributes redirectAttributes) throws ServletException {
        if (bindingResult.hasErrors()) {
            return VIEWS_DELETE_ACCOUNT_FORM;
        }
        UserId userId = UserId.parse(principal.getName());
        String typedPassword = Objects.requireNonNull(deleteAccountForm.getPassword());
        Password password = new Password(typedPassword);
        if (!this.verifyPasswordService.verify(userId, password)) {
            bindingResult.rejectValue("password", "password.wrong", "The current password is wrong");
            return VIEWS_DELETE_ACCOUNT_FORM;
        }
        this.deleteUserService.delete(userId);
        request.logout();
        redirectAttributes.addFlashAttribute("message", "account.deleted");
        return "redirect:/login";
    }
}
