package com.nevhuram.management.clients;

import java.security.Principal;
import java.util.List;
import java.util.UUID;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/clients")
public class ClientController {
    private final ClientService clients;
    public ClientController(ClientService clients) { this.clients = clients; }
    public record ClientPage(List<ClientSummary> content, int number, int totalPages, long totalElements) { }
    @GetMapping
    public ClientPage list(@RequestParam(defaultValue = "") String query, @RequestParam(defaultValue = "false") boolean includeArchived,
                           @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        var result = clients.list(query, includeArchived, page, size);
        return new ClientPage(result.getContent(), result.getNumber(), result.getTotalPages(), result.getTotalElements());
    }
    @GetMapping("/{id}") public ClientSummary get(@PathVariable UUID id) { return clients.get(id); }
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public ClientSummary create(@Valid @RequestBody ClientRequest request, Principal principal) { return clients.create(request, principal.getName()); }
    @PutMapping("/{id}") public ClientSummary update(@PathVariable UUID id, @Valid @RequestBody ClientRequest request, Principal principal) { return clients.update(id, request, principal.getName()); }
    @PostMapping("/{id}/archive") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void archive(@PathVariable UUID id, Principal principal) { clients.archive(id, principal.getName()); }
}
