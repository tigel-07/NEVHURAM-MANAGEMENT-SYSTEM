package com.nevhuram.management.security;

import java.io.IOException;
import com.nevhuram.management.common.ApiErrors;
import com.nevhuram.management.users.AccountRepository;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.web.filter.OncePerRequestFilter;

public class ActiveAccountFilter extends OncePerRequestFilter {
    private final AccountRepository accounts;
    public ActiveAccountFilter(AccountRepository accounts) { this.accounts = accounts; }
    @Override protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain) throws ServletException, IOException {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated() && !(authentication instanceof AnonymousAuthenticationToken)) {
            boolean valid = accounts.findByUsername(authentication.getName()).filter(account -> account.isActive()
                && authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_" + account.getRole().name()))).isPresent();
            if (!valid) {
                new SecurityContextLogoutHandler().logout(request, response, authentication);
                ApiErrors.unauthorised(response);
                return;
            }
        }
        chain.doFilter(request, response);
    }
}
