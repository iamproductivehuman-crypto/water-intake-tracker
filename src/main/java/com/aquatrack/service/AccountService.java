package com.aquatrack.service;

import com.aquatrack.model.Account;
import com.aquatrack.model.Role;
import com.aquatrack.repository.AccountRepository;
import com.aquatrack.repository.WaterEntryRepository;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class AccountService {

    private final AccountRepository accounts;
    private final WaterEntryRepository entries;
    private final PasswordEncoder passwordEncoder;
    private final Clock clock;
    private final String masterPassword;

    public AccountService(AccountRepository accounts, WaterEntryRepository entries,
                          PasswordEncoder passwordEncoder, Clock clock,
                          @Value("${app.admin-master-password}") String masterPassword) {
        this.accounts = accounts;
        this.entries = entries;
        this.passwordEncoder = passwordEncoder;
        this.clock = clock;
        this.masterPassword = masterPassword;
    }

    public static String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    @Transactional(readOnly = true)
    public boolean emailTaken(String email) {
        return accounts.existsByEmail(normalizeEmail(email));
    }

    public boolean isMasterPassword(String candidate) {
        return candidate != null && MessageDigest.isEqual(
                candidate.getBytes(StandardCharsets.UTF_8),
                masterPassword.getBytes(StandardCharsets.UTF_8));
    }

    public Account register(String name, String email, String rawPassword, Role role) {
        return accounts.save(new Account(name.trim(), normalizeEmail(email),
                passwordEncoder.encode(rawPassword), role, LocalDate.now(clock)));
    }

    @Transactional(readOnly = true)
    public Account get(Long id) {
        return accounts.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public Account getByEmail(String email) {
        return accounts.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    public void updateProfile(Long id, String name, Integer weightKg, int dailyGoalMl, int reminderMinutes) {
        Account account = get(id);
        account.setName(name.trim());
        account.setWeightKg(weightKg);
        account.setDailyGoalMl(dailyGoalMl);
        account.setReminderMinutes(reminderMinutes);
        accounts.save(account);
    }

    /** Returns false when the current password does not match. */
    public boolean changePassword(Long id, String currentPassword, String newPassword) {
        Account account = get(id);
        if (!passwordEncoder.matches(currentPassword, account.getPasswordHash())) {
            return false;
        }
        account.setPasswordHash(passwordEncoder.encode(newPassword));
        accounts.save(account);
        return true;
    }

    @Transactional(readOnly = true)
    public List<Account> searchUsers(String query) {
        String needle = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        return accounts.findByRoleOrderByNameAsc(Role.USER).stream()
                .filter(a -> a.getName().toLowerCase(Locale.ROOT).contains(needle)
                        || a.getEmail().contains(needle))
                .toList();
    }

    @Transactional(readOnly = true)
    public long countUsers() {
        return accounts.countByRole(Role.USER);
    }

    /** Admins can manage regular users only, never other admins. */
    @Transactional(readOnly = true)
    public Account getUser(Long id) {
        Account account = get(id);
        if (account.isAdmin()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        return account;
    }

    public void toggleEnabled(Long id) {
        Account account = getUser(id);
        account.setEnabled(!account.isEnabled());
        accounts.save(account);
    }

    public void deleteUser(Long id) {
        Account account = getUser(id);
        entries.deleteAllForAccount(account.getId());
        accounts.delete(account);
    }
}
