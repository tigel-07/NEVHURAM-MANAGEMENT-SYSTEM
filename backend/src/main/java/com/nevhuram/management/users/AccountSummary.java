package com.nevhuram.management.users;
import java.time.Instant;
import java.util.UUID;
public record AccountSummary(UUID id, String username, String displayName, Role role, boolean active, Instant createdAt, Instant updatedAt) {
    public static AccountSummary from(StaffAccount account) {
        return new AccountSummary(account.getId(), account.getUsername(), account.getDisplayName(), account.getRole(), account.isActive(), account.getCreatedAt(), account.getUpdatedAt());
    }
}
