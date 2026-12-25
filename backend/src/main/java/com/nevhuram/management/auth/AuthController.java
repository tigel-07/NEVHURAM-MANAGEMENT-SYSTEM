package com.nevhuram.management.auth;
import java.security.Principal;
import com.nevhuram.management.users.*;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AccountService accounts;
    public AuthController(AccountService accounts) { this.accounts = accounts; }
    public record TokenResponse(String token, String headerName) {}
    @GetMapping("/csrf")
    public TokenResponse csrf(CsrfToken token, HttpServletResponse response) {
        response.setHeader("Cache-Control", "no-store");
        return new TokenResponse(token.getToken(), token.getHeaderName());
    }
    @GetMapping("/session")
    public AccountSummary session(Principal principal, HttpServletResponse response) {
        response.setHeader("Cache-Control", "no-store");
        return accounts.current(principal.getName());
    }
}
