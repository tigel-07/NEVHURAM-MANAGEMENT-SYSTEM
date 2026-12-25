package com.nevhuram.management.users;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.UUID;
import com.nevhuram.management.common.ApiException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AccountService {
    private final AccountRepository accounts;
    private final PasswordEncoder passwords;
    private final JdbcTemplate jdbc;
    public AccountService(AccountRepository accounts, PasswordEncoder passwords, JdbcTemplate jdbc) {
        this.accounts = accounts; this.passwords = passwords; this.jdbc = jdbc;
    }
    public static String normalise(String username) { return username.strip().toLowerCase(Locale.ROOT); }
    public static void validatePassword(String password) {
        if (password == null || password.isBlank() || password.length() < 12 || password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Use a password of at least 12 characters and at most 72 UTF-8 bytes.");
        }
    }
    private StaffAccount newAccount(String username, String displayName, String password, Role role) {
        String login = normalise(username);
        if (!login.matches("[a-z0-9._-]{3,64}") || displayName.isBlank() || displayName.strip().length() > 120) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Provide a valid login name and display name.");
        }
        validatePassword(password);
        if (accounts.findByUsername(login).isPresent()) throw new ApiException(HttpStatus.CONFLICT, "That login name is already in use.");
        return accounts.saveAndFlush(new StaffAccount(login, displayName.strip(), passwords.encode(password), role));
    }
    @Transactional
    public AccountSummary createStaff(CreateStaffRequest request) {
        return AccountSummary.from(newAccount(request.username(), request.displayName(), request.password(), Role.STAFF));
    }
    @Transactional(readOnly = true)
    public Page<AccountSummary> list(int page, int size) {
        if (page < 0 || size < 1 || size > 100) throw new ApiException(HttpStatus.BAD_REQUEST, "Use page >= 0 and size between 1 and 100.");
        return accounts.findAll(PageRequest.of(page, size, Sort.by("createdAt").descending().and(Sort.by("id")))).map(AccountSummary::from);
    }
    @Transactional(readOnly = true)
    public AccountSummary current(String username) {
        return AccountSummary.from(accounts.findByUsername(normalise(username)).filter(StaffAccount::isActive)
            .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Sign in with an active account to continue.")));
    }
    @Transactional
    public void deactivate(UUID id) {
        // Serialize account-state changes, including future administrator-management extensions.
        jdbc.execute("LOCK TABLE staff_account IN SHARE ROW EXCLUSIVE MODE");
        var account = accounts.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Account not found."));
        if (account.isActive() && account.getRole() == Role.ADMIN && accounts.countByRoleAndActiveTrue(Role.ADMIN) <= 1) {
            throw new ApiException(HttpStatus.CONFLICT, "The last active administrator cannot be deactivated.");
        }
        account.deactivate();
    }
    @Transactional
    public AccountSummary bootstrap(String username, String displayName, String password) {
        jdbc.execute("LOCK TABLE staff_account IN SHARE ROW EXCLUSIVE MODE");
        if (accounts.existsByRole(Role.ADMIN)) throw new ApiException(HttpStatus.CONFLICT, "An administrator already exists; bootstrap is disabled.");
        return AccountSummary.from(newAccount(username, displayName, password, Role.ADMIN));
    }
    @Transactional(readOnly = true)
    public boolean hasAdministrator() { return accounts.existsByRole(Role.ADMIN); }
}
