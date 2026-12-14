package com.aquatrack.web;

import com.aquatrack.model.Role;
import com.aquatrack.service.AccountService;
import com.aquatrack.web.form.RegisterForm;
import jakarta.validation.Valid;
import java.util.Objects;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class AuthController {

    private final AccountService accountService;

    public AuthController(AccountService accountService) {
        this.accountService = accountService;
    }

    @GetMapping("/")
    public String index(Authentication authentication) {
        return authentication == null ? "index" : "redirect:/home";
    }

    /** Sends each role to its own dashboard after login. */
    @GetMapping("/home")
    public String home(Authentication authentication) {
        boolean admin = authentication.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
        return admin ? "redirect:/admin" : "redirect:/app";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String registerPage(@ModelAttribute("form") RegisterForm form, Model model) {
        model.addAttribute("adminMode", false);
        return "register";
    }

    @GetMapping("/admin/register")
    public String adminRegisterPage(@ModelAttribute("form") RegisterForm form, Model model) {
        model.addAttribute("adminMode", true);
        return "register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("form") RegisterForm form, BindingResult result, Model model) {
        return create(form, result, model, Role.USER);
    }

    @PostMapping("/admin/register")
    public String registerAdmin(@Valid @ModelAttribute("form") RegisterForm form, BindingResult result,
                                Model model) {
        if (!accountService.isMasterPassword(form.getMasterPassword())) {
            result.rejectValue("masterPassword", "invalid", "Master password is incorrect");
        }
        return create(form, result, model, Role.ADMIN);
    }

    private String create(RegisterForm form, BindingResult result, Model model, Role role) {
        model.addAttribute("adminMode", role == Role.ADMIN);
        if (!Objects.equals(form.getPassword(), form.getConfirmPassword())) {
            result.rejectValue("confirmPassword", "mismatch", "Passwords do not match");
        }
        // The master password check comes first so outsiders cannot probe for admin emails.
        if (!result.hasErrors() && accountService.emailTaken(form.getEmail())) {
            result.rejectValue("email", "taken", "An account with this email already exists");
        }
        if (result.hasErrors()) {
            return "register";
        }
        try {
            accountService.register(form.getName(), form.getEmail(), form.getPassword(), role);
        } catch (DataIntegrityViolationException e) {
            result.rejectValue("email", "taken", "An account with this email already exists");
            return "register";
        }
        return "redirect:/login?registered";
    }
}
