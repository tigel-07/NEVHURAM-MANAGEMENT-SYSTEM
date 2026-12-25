package com.nevhuram.management.projects;

import java.time.LocalDate;
import java.util.Locale;
import java.util.UUID;
import com.nevhuram.management.clients.Client;
import com.nevhuram.management.clients.ClientRepository;
import com.nevhuram.management.common.ApiException;
import com.nevhuram.management.users.AccountRepository;
import com.nevhuram.management.users.AccountService;
import com.nevhuram.management.users.StaffAccount;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProjectService {
    private final ProjectRepository projects; private final ClientRepository clients; private final AccountRepository accounts;
    public ProjectService(ProjectRepository projects, ClientRepository clients, AccountRepository accounts) { this.projects = projects; this.clients = clients; this.accounts = accounts; }
    @Transactional(readOnly = true)
    public Page<ProjectSummary> list(String query, UUID clientId, ProjectStatus status, boolean includeArchived, int page, int size) {
        if (page < 0 || size < 1 || size > 100) throw new ApiException(HttpStatus.BAD_REQUEST, "Use page >= 0 and size between 1 and 100.");
        return projects.search(optional(query, 160), clientId, status, includeArchived, PageRequest.of(page, size, Sort.by("projectReference").ascending().and(Sort.by("id")))).map(ProjectSummary::from);
    }
    @Transactional(readOnly = true) public ProjectSummary get(UUID id) { return ProjectSummary.from(find(id)); }
    @Transactional public ProjectSummary create(ProjectRequest request, String username) {
        String reference = reference(request.projectReference());
        if (projects.findByProjectReference(reference).isPresent()) throw new ApiException(HttpStatus.CONFLICT, "That project reference is already in use.");
        validateDates(request.startDate(), request.targetCompletionDate());
        StaffAccount actor = actor(username);
        return ProjectSummary.from(projects.save(new CompanyProject(reference, required(request.name(), 160), client(request.clientId()), required(request.siteLocation(), 500), required(request.workDescription(), 5000), staff(request.responsibleStaffId()), request.startDate(), request.targetCompletionDate(), request.status(), actor)));
    }
    @Transactional public ProjectSummary update(UUID id, ProjectRequest request, String username) {
        CompanyProject project = find(id);
        if (project.getArchivedAt() != null) throw new ApiException(HttpStatus.CONFLICT, "Archived projects cannot be edited.");
        String reference = reference(request.projectReference());
        projects.findByProjectReference(reference).filter(existing -> !existing.getId().equals(id)).ifPresent(existing -> { throw new ApiException(HttpStatus.CONFLICT, "That project reference is already in use."); });
        validateDates(request.startDate(), request.targetCompletionDate());
        project.update(reference, required(request.name(), 160), client(request.clientId()), required(request.siteLocation(), 500), required(request.workDescription(), 5000), staff(request.responsibleStaffId()), request.startDate(), request.targetCompletionDate(), request.status(), actor(username));
        return ProjectSummary.from(project);
    }
    @Transactional public void archive(UUID id, String username) {
        CompanyProject project = find(id);
        if (project.getArchivedAt() != null) throw new ApiException(HttpStatus.CONFLICT, "Project is already archived.");
        project.archive(actor(username));
    }
    private CompanyProject find(UUID id) { return projects.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Project not found.")); }
    private Client client(UUID id) {
        Client client = clients.findById(id).orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Choose an existing active client."));
        if (client.getArchivedAt() != null) throw new ApiException(HttpStatus.BAD_REQUEST, "Choose an active client.");
        return client;
    }
    private StaffAccount staff(UUID id) { return accounts.findById(id).filter(StaffAccount::isActive).orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Choose an active responsible staff account.")); }
    private StaffAccount actor(String username) { return accounts.findByUsername(AccountService.normalise(username)).filter(StaffAccount::isActive).orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Sign in with an active account to continue.")); }
    private static String reference(String value) { return required(value, 64).toUpperCase(Locale.ROOT); }
    private static void validateDates(LocalDate startDate, LocalDate targetCompletionDate) { if (startDate != null && targetCompletionDate != null && targetCompletionDate.isBefore(startDate)) throw new ApiException(HttpStatus.BAD_REQUEST, "The target completion date cannot be before the start date."); }
    private static String required(String value, int limit) { String cleaned = value == null ? "" : value.strip(); if (cleaned.isBlank() || cleaned.length() > limit) throw new ApiException(HttpStatus.BAD_REQUEST, "Provide valid project details."); return cleaned; }
    private static String optional(String value, int limit) { if (value == null || value.isBlank()) return ""; String cleaned = value.strip(); if (cleaned.length() > limit) throw new ApiException(HttpStatus.BAD_REQUEST, "Provide a valid search term."); return cleaned; }
}
