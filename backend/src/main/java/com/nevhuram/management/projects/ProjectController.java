package com.nevhuram.management.projects;

import java.security.Principal;
import java.util.List;
import java.util.UUID;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/projects")
public class ProjectController {
    private final ProjectService projects;
    public ProjectController(ProjectService projects) { this.projects = projects; }
    public record ProjectPage(List<ProjectSummary> content, int number, int totalPages, long totalElements) { }
    @GetMapping public ProjectPage list(@RequestParam(defaultValue = "") String query, @RequestParam(required = false) UUID clientId, @RequestParam(required = false) ProjectStatus status,
                                        @RequestParam(defaultValue = "false") boolean includeArchived, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        var result = projects.list(query, clientId, status, includeArchived, page, size); return new ProjectPage(result.getContent(), result.getNumber(), result.getTotalPages(), result.getTotalElements());
    }
    @GetMapping("/{id}") public ProjectSummary get(@PathVariable UUID id) { return projects.get(id); }
    @PostMapping @ResponseStatus(HttpStatus.CREATED) public ProjectSummary create(@Valid @RequestBody ProjectRequest request, Principal principal) { return projects.create(request, principal.getName()); }
    @PutMapping("/{id}") public ProjectSummary update(@PathVariable UUID id, @Valid @RequestBody ProjectRequest request, Principal principal) { return projects.update(id, request, principal.getName()); }
    @PostMapping("/{id}/archive") @ResponseStatus(HttpStatus.NO_CONTENT) public void archive(@PathVariable UUID id, Principal principal) { projects.archive(id, principal.getName()); }
}
