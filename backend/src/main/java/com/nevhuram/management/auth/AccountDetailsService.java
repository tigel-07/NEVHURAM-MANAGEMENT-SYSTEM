package com.nevhuram.management.auth;
import com.nevhuram.management.users.*;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;
@Service
public class AccountDetailsService implements UserDetailsService {
    private final AccountRepository accounts;
    public AccountDetailsService(AccountRepository accounts) { this.accounts = accounts; }
    @Override public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        var account = accounts.findByUsername(AccountService.normalise(username))
            .orElseThrow(() -> new UsernameNotFoundException("Invalid credentials"));
        return User.withUsername(account.getUsername()).password(account.getPasswordHash())
            .roles(account.getRole().name()).disabled(!account.isActive()).build();
    }
}
