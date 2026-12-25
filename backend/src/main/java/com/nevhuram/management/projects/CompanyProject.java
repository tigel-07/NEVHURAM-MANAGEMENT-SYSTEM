package com.nevhuram.management.projects;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;
import com.nevhuram.management.clients.Client;
import com.nevhuram.management.users.StaffAccount;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

@Entity
@Table(name = "company_project")
public class CompanyProject {
    @Id @GeneratedValue(strategy = GenerationType.UUID) private UUID id;
    @Column(name = "project_reference", nullable = false, unique = true, length = 64) private String projectReference;
    @Column(nullable = false, length = 160) private String name;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "client_id", nullable = false) private Client client;
    @Column(nullable = false, length = 500) private String siteLocation;
    @Column(nullable = false, length = 5000) private String workDescription;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "responsible_staff_id", nullable = false) private StaffAccount responsibleStaff;
    private LocalDate startDate;
    private LocalDate targetCompletionDate;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20) private ProjectStatus status;
    private Instant archivedAt;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "archived_by_id") private StaffAccount archivedBy;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "created_by_id", nullable = false, updatable = false) private StaffAccount createdBy;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "updated_by_id", nullable = false) private StaffAccount updatedBy;
    @CreationTimestamp @Column(nullable = false, updatable = false) private Instant createdAt;
    @UpdateTimestamp @Column(nullable = false) private Instant updatedAt;

    protected CompanyProject() { }
    public CompanyProject(String reference, String name, Client client, String siteLocation, String workDescription, StaffAccount responsibleStaff, LocalDate startDate, LocalDate targetCompletionDate, ProjectStatus status, StaffAccount actor) {
        this.projectReference = reference; this.name = name; this.client = client; this.siteLocation = siteLocation; this.workDescription = workDescription;
        this.responsibleStaff = responsibleStaff; this.startDate = startDate; this.targetCompletionDate = targetCompletionDate; this.status = status; this.createdBy = actor; this.updatedBy = actor;
    }
    public void update(String reference, String name, Client client, String siteLocation, String workDescription, StaffAccount responsibleStaff, LocalDate startDate, LocalDate targetCompletionDate, ProjectStatus status, StaffAccount actor) {
        this.projectReference = reference; this.name = name; this.client = client; this.siteLocation = siteLocation; this.workDescription = workDescription;
        this.responsibleStaff = responsibleStaff; this.startDate = startDate; this.targetCompletionDate = targetCompletionDate; this.status = status; this.updatedBy = actor;
    }
    public void archive(StaffAccount actor) { if (archivedAt == null) { archivedAt = Instant.now(); archivedBy = actor; updatedBy = actor; } }
    public UUID getId() { return id; }
    public String getProjectReference() { return projectReference; }
    public String getName() { return name; }
    public Client getClient() { return client; }
    public String getSiteLocation() { return siteLocation; }
    public String getWorkDescription() { return workDescription; }
    public StaffAccount getResponsibleStaff() { return responsibleStaff; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getTargetCompletionDate() { return targetCompletionDate; }
    public ProjectStatus getStatus() { return status; }
    public Instant getArchivedAt() { return archivedAt; }
    public StaffAccount getArchivedBy() { return archivedBy; }
    public StaffAccount getCreatedBy() { return createdBy; }
    public StaffAccount getUpdatedBy() { return updatedBy; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
