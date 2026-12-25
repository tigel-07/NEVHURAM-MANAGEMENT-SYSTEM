package com.nevhuram.management.clients;

import java.time.Instant;
import java.util.UUID;

public record ClientSummary(UUID id, String name, String phone, String email, String address, String notes,
                            Instant createdAt, Instant updatedAt, Instant archivedAt,
                            Person createdBy, Person updatedBy, Person archivedBy) {
    public record Person(UUID id, String displayName) { }
    static ClientSummary from(Client client) {
        return new ClientSummary(client.getId(), client.getName(), client.getPhone(), client.getEmail(), client.getAddress(), client.getNotes(),
            client.getCreatedAt(), client.getUpdatedAt(), client.getArchivedAt(),
            person(client.getCreatedBy()), person(client.getUpdatedBy()), person(client.getArchivedBy()));
    }
    private static Person person(com.nevhuram.management.users.StaffAccount account) {
        return account == null ? null : new Person(account.getId(), account.getDisplayName());
    }
}
