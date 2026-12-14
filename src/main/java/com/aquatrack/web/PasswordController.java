package com.aquatrack.web;

import com.aquatrack.service.AccountService;
import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Password change, shared by users and admins. */
@Controller
public class PasswordController {

    private final AccountService accountService;

    public PasswordController(AccountService accountService) {
        this.accountService = accountService;
    }

    @GetMapping("/password")
    public String page() {
        return "password";
    }

    @PostMapping("/password")
    public String change(Principal principal, @RequestParam String currentPassword,
                         @RequestParam String newPassword, @RequestParam String confirmPassword,
                         RedirectAttributes redirect) {
        Long id = accountService.getByEmail(principal.getName()).getId();
        if (newPassword.length() < 8 || newPassword.length() > 64) {
            redirect.addFlashAttribute("error", "New password must be 8 to 64 characters");
        } else if (!newPassword.equals(confirmPassword)) {
            redirect.addFlashAttribute("error", "New passwords do not match");
        } else if (!accountService.changePassword(id, currentPassword, newPassword)) {
            redirect.addFlashAttribute("error", "Current password is incorrect");
        } else {
            redirect.addFlashAttribute("message", "Password changed");
        }
        return "redirect:/password";
    }
}
