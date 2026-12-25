package com.nevhuram.management;
import com.nevhuram.management.common.*;
import com.nevhuram.management.security.SecurityConfig;
import com.nevhuram.management.users.AccountRepository;
import com.nevhuram.management.config.PasswordConfig;
import com.nevhuram.management.auth.AccountDetailsService;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.mock.web.MockServletContext;
import org.springframework.web.context.support.AnnotationConfigWebApplicationContext;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
class FoundationSecurityTest {
 @Configuration @EnableWebMvc @EnableWebSecurity static class WebConfig {
  @org.springframework.context.annotation.Bean AccountRepository accounts() { return org.mockito.Mockito.mock(AccountRepository.class); }
 }
 @ParameterizedTest @ValueSource(strings={"default", "local"})
 void healthPublicAndBusinessDenied(String profile) throws Exception {
  try (var context = new AnnotationConfigWebApplicationContext()) {
   context.setServletContext(new MockServletContext());
   context.getEnvironment().setActiveProfiles(profile);
   context.register(WebConfig.class, SecurityConfig.class, PasswordConfig.class, AccountDetailsService.class, HealthController.class, ApiErrors.class);
   context.refresh();
   var mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
   mvc.perform(get("/api/health")).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("UP"));
   for (String path : new String[]{"/api/clients", "/api/projects", "/api/documents", "/api/users", "/api/unknown"}) {
    mvc.perform(get(path)).andExpect(status().isUnauthorized()).andExpect(content().contentType("application/problem+json")).andExpect(jsonPath("$.status").value(401));
   }
   mvc.perform(post("/api/clients")).andExpect(status().isForbidden()).andExpect(jsonPath("$.status").value(403));
   if (profile.equals("default")) mvc.perform(get("/v3/api-docs")).andExpect(status().isUnauthorized());
  }
 }
}
