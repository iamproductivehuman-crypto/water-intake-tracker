package com.aquatrack.web;

import com.aquatrack.model.Account;
import com.aquatrack.repository.AccountRepository;
import java.security.Principal;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/** Makes the signed-in account available to the navigation bar. */
@ControllerAdvice
public class GlobalModel {

    private final AccountRepository accounts;

    public GlobalModel(AccountRepository accounts) {
        this.accounts = accounts;
    }

    @ModelAttribute("me")
    public Account me(Principal principal) {
        return principal == null ? null : accounts.findByEmail(principal.getName()).orElse(null);
    }
}
