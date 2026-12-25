package com.nevhuram.management.projects;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record ProjectSummary(UUID id, String projectReference, String name, ClientRef client, String siteLocation, String workDescription,
                             AccountRef responsibleStaff, LocalDate startDate, LocalDate targetCompletionDate, ProjectStatus status,
                             Instant createdAt, Instant updatedAt, Instant archivedAt, AccountRef createdBy, AccountRef updatedBy, AccountRef archivedBy) {
    public record ClientRef(UUID id, String name) { }
    public record AccountRef(UUID id, String displayName) { }
    static ProjectSummary from(CompanyProject project) {
        return new ProjectSummary(project.getId(), project.getProjectReference(), project.getName(), new ClientRef(project.getClient().getId(), project.getClient().getName()),
            project.getSiteLocation(), project.getWorkDescription(), account(project.getResponsibleStaff()), project.getStartDate(), project.getTargetCompletionDate(), project.getStatus(),
            project.getCreatedAt(), project.getUpdatedAt(), project.getArchivedAt(), account(project.getCreatedBy()), account(project.getUpdatedBy()), account(project.getArchivedBy()));
    }
    private static AccountRef account(com.nevhuram.management.users.StaffAccount account) { return account == null ? null : new AccountRef(account.getId(), account.getDisplayName()); }
}
