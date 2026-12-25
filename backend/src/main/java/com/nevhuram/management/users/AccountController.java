package com.nevhuram.management.users;

import java.util.List;
import java.util.UUID;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class AccountController {
    private final AccountService accounts;
    public AccountController(AccountService accounts) { this.accounts = accounts; }
    public record AccountPage(List<AccountSummary> content, int number, int totalPages, long totalElements) {}
    @GetMapping
    public AccountPage list(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        var result = accounts.list(page, size);
        return new AccountPage(result.getContent(), result.getNumber(), result.getTotalPages(), result.getTotalElements());
    }
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public AccountSummary create(@Valid @RequestBody CreateStaffRequest request) { return accounts.createStaff(request); }
    @PostMapping("/{id}/deactivate") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivate(@PathVariable UUID id) { accounts.deactivate(id); }
}
