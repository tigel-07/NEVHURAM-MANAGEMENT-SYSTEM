package com.nevhuram.management.security;

import com.nevhuram.management.common.ApiErrors;
import com.nevhuram.management.users.AccountRepository;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.AuthorizationFilter;
import org.springframework.security.web.savedrequest.NullRequestCache;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
public class SecurityConfig {
    @Bean SecurityFilterChain security(HttpSecurity http, Environment environment, AccountRepository accounts) throws Exception {
        http.authorizeHttpRequests(auth -> {
            auth.requestMatchers(HttpMethod.GET, "/api/health", "/api/auth/csrf").permitAll();
            auth.requestMatchers(HttpMethod.POST, "/api/auth/login").permitAll();
            if (environment.acceptsProfiles(Profiles.of("local"))) {
                auth.requestMatchers("/v3/api-docs", "/v3/api-docs/**", "/swagger-ui.html", "/swagger-ui/**").permitAll();
            }
            auth.requestMatchers("/api/auth/session").authenticated();
            auth.requestMatchers("/api/users", "/api/users/**").hasRole("ADMIN");
            auth.requestMatchers("/api/clients", "/api/clients/**").hasRole("ADMIN");
            auth.requestMatchers("/api/projects", "/api/projects/**").hasRole("ADMIN");
            auth.anyRequest().denyAll();
        });
        http.requestCache(cache -> cache.requestCache(new NullRequestCache()));
        http.formLogin(form -> form.loginPage("/login").loginProcessingUrl("/api/auth/login")
            .successHandler((req, res, auth) -> { res.setContentType("application/json"); res.getWriter().write("{\"status\":\"authenticated\"}"); })
            .failureHandler((req, res, ex) -> ApiErrors.unauthorised(res)));
        http.logout(logout -> logout.logoutUrl("/api/auth/logout").deleteCookies("NEVHURAM_SESSION")
            .logoutSuccessHandler((req, res, auth) -> res.setStatus(204)));
        http.sessionManagement(session -> session.sessionFixation(fixation -> fixation.changeSessionId()));
        http.exceptionHandling(errors -> errors.authenticationEntryPoint((req, res, ex) -> ApiErrors.unauthorised(res))
            .accessDeniedHandler((req, res, ex) -> ApiErrors.forbidden(res)));
        http.addFilterBefore(new ActiveAccountFilter(accounts), AuthorizationFilter.class);
        http.addFilterBefore(new LoginInputFilter(), UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
}
