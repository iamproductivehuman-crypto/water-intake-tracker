package com.aquatrack.config;

import com.aquatrack.model.Account;
import com.aquatrack.repository.AccountRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.security.Principal;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/** Signs out sessions whose account was disabled or deleted after login. */
@Component
public class ActiveAccountInterceptor implements HandlerInterceptor {

    private final AccountRepository accounts;

    public ActiveAccountInterceptor(AccountRepository accounts) {
        this.accounts = accounts;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws IOException {
        Principal principal = request.getUserPrincipal();
        if (principal == null) {
            return true;
        }
        boolean active = accounts.findByEmail(principal.getName()).map(Account::isEnabled).orElse(false);
        if (active) {
            return true;
        }
        if (request.getSession(false) != null) {
            request.getSession(false).invalidate();
        }
        response.sendRedirect(request.getContextPath() + "/login?disabled");
        return false;
    }
}
