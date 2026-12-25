package com.nevhuram.management.clients;

import java.util.UUID;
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
public class ClientService {
    private final ClientRepository clients;
    private final AccountRepository accounts;
    public ClientService(ClientRepository clients, AccountRepository accounts) { this.clients = clients; this.accounts = accounts; }

    @Transactional(readOnly = true)
    public Page<ClientSummary> list(String query, boolean includeArchived, int page, int size) {
        if (page < 0 || size < 1 || size > 100) throw new ApiException(HttpStatus.BAD_REQUEST, "Use page >= 0 and size between 1 and 100.");
        String cleanedQuery = optional(query, 160);
        return clients.search(cleanedQuery == null ? "" : cleanedQuery, includeArchived,
            PageRequest.of(page, size, Sort.by("name").ascending().and(Sort.by("id")))).map(ClientSummary::from);
    }
    @Transactional(readOnly = true)
    public ClientSummary get(UUID id) { return ClientSummary.from(find(id)); }
    @Transactional
    public ClientSummary create(ClientRequest request, String username) {
        StaffAccount actor = actor(username);
        return ClientSummary.from(clients.save(new Client(clean(request.name(), 160), clean(request.phone(), 64), optional(request.email(), 254), optional(request.address(), 500), optional(request.notes(), 5000), actor)));
    }
    @Transactional
    public ClientSummary update(UUID id, ClientRequest request, String username) {
        Client client = find(id);
        if (client.getArchivedAt() != null) throw new ApiException(HttpStatus.CONFLICT, "Archived clients cannot be edited.");
        client.update(clean(request.name(), 160), clean(request.phone(), 64), optional(request.email(), 254), optional(request.address(), 500), optional(request.notes(), 5000), actor(username));
        return ClientSummary.from(client);
    }
    @Transactional
    public void archive(UUID id, String username) {
        Client client = find(id);
        if (client.getArchivedAt() != null) throw new ApiException(HttpStatus.CONFLICT, "Client is already archived.");
        client.archive(actor(username));
    }
    private Client find(UUID id) { return clients.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Client not found.")); }
    private StaffAccount actor(String username) {
        return accounts.findByUsername(AccountService.normalise(username)).filter(StaffAccount::isActive)
            .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Sign in with an active account to continue."));
    }
    private static String clean(String value, int limit) {
        String cleaned = value == null ? "" : value.strip();
        if (cleaned.isBlank() || cleaned.length() > limit) throw new ApiException(HttpStatus.BAD_REQUEST, "Provide valid client details.");
        return cleaned;
    }
    private static String optional(String value, int limit) {
        if (value == null || value.isBlank()) return null;
        String cleaned = value.strip();
        if (cleaned.length() > limit) throw new ApiException(HttpStatus.BAD_REQUEST, "Provide valid client details.");
        return cleaned;
    }
}
