package com.nevhuram.management.security;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import com.nevhuram.management.common.ApiErrors;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.filter.OncePerRequestFilter;

/** Reject malformed credentials before invoking the password encoder. CSRF still runs first. */
public class LoginInputFilter extends OncePerRequestFilter {
    @Override protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain) throws ServletException, IOException {
        if (request.getMethod().equals("POST") && request.getServletPath().equals("/api/auth/login")) {
            String username = request.getParameter("username");
            String password = request.getParameter("password");
            if (username == null || username.isBlank() || username.length() > 64 || password == null
                    || password.isBlank() || password.getBytes(StandardCharsets.UTF_8).length > 72) {
                ApiErrors.unauthorised(response);
                return;
            }
        }
        chain.doFilter(request, response);
    }
}
