package com.nevhuram.management;

import java.net.*;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import com.nevhuram.management.common.ApiException;
import com.nevhuram.management.users.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.Environment;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import static org.junit.jupiter.api.Assertions.*;

/** Owns a fresh random schema. Never creates test accounts in the application's public schema. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@EnabledIfEnvironmentVariable(named = "RUN_DB_TESTS", matches = "true")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class AuthenticationDatabaseTest {
    static final String SCHEMA = "auth_it_" + UUID.randomUUID().toString().replace("-", "");
    @DynamicPropertySource static void isolate(DynamicPropertyRegistry properties) {
        properties.add("spring.flyway.schemas", () -> SCHEMA);
        properties.add("spring.flyway.default-schema", () -> SCHEMA);
        properties.add("spring.jpa.properties.hibernate.default_schema", () -> SCHEMA);
        properties.add("spring.datasource.hikari.schema", () -> SCHEMA);
        properties.add("debug", () -> "false");
    }
    @Autowired AccountService accounts;
    @Autowired AccountRepository repository;
    @Autowired PasswordEncoder passwords;
    @Autowired JdbcTemplate jdbc;
    @Autowired Environment environment;
    final JsonMapper json = JsonMapper.builder().build();
    String origin() { return "http://127.0.0.1:" + environment.getRequiredProperty("local.server.port"); }
    class Browser implements AutoCloseable {
        final CookieManager cookies = new CookieManager(null, CookiePolicy.ACCEPT_ALL);
        final HttpClient client = HttpClient.newBuilder().cookieHandler(cookies).build();
        HttpResponse<String> request(String method, String path, String body, String contentType, JsonNode csrf) throws Exception {
            var request = HttpRequest.newBuilder(URI.create(origin() + path)).header("Accept", "application/json");
            if (contentType != null) request.header("Content-Type", contentType);
            if (csrf != null) request.header(csrf.get("headerName").asText(), csrf.get("token").asText());
            request.method(method, body == null ? HttpRequest.BodyPublishers.noBody() : HttpRequest.BodyPublishers.ofString(body));
            return client.send(request.build(), HttpResponse.BodyHandlers.ofString());
        }
        HttpResponse<String> get(String path) throws Exception { return request("GET", path, null, null, null); }
        JsonNode csrf() throws Exception { var response = get("/api/auth/csrf"); assertEquals(200, response.statusCode()); return json.readTree(response.body()); }
        HttpResponse<String> login(String username, String password) throws Exception {
            return request("POST", "/api/auth/login", "username=" + URLEncoder.encode(username, StandardCharsets.UTF_8) + "&password=" + URLEncoder.encode(password, StandardCharsets.UTF_8), "application/x-www-form-urlencoded", csrf());
        }
        HttpResponse<String> post(String path, String body) throws Exception { return request("POST", path, body, "application/json", csrf()); }
        String sessionId() { return cookies.getCookieStore().getCookies().stream().filter(c -> c.getName().equals("NEVHURAM_SESSION")).findFirst().orElseThrow().getValue(); }
        @Override public void close() { client.close(); }
    }

    @AfterAll void removeOnlyOwnedTestSchema() { jdbc.execute("DROP SCHEMA " + SCHEMA + " CASCADE"); }

    @Test void bootstrapLoginRolesDeactivationAndLogoutPersistCorrectly() throws Exception {
        String administratorPassword = UUID.randomUUID() + "X!";
        String staffPassword = UUID.randomUUID() + "Y!";
        var administrator = accounts.bootstrap("administrator", "Test Administrator", administratorPassword);
        assertThrows(ApiException.class, () -> accounts.bootstrap("second-admin", "Another Admin", administratorPassword));
        var stored = repository.findByUsername("administrator").orElseThrow();
        assertNotEquals(administratorPassword, stored.getPasswordHash());
        assertTrue(passwords.matches(administratorPassword, stored.getPasswordHash()));

        try (var admin = new Browser(); var staff = new Browser()) {
            assertEquals(401, admin.get("/api/users").statusCode());
            assertEquals(403, admin.request("POST", "/api/auth/login", "username=administrator&password=invalid", "application/x-www-form-urlencoded", null).statusCode());
            assertEquals(401, admin.login("administrator", "incorrect-password").statusCode());
            assertEquals(401, admin.login("administrator", "x".repeat(73)).statusCode());
            admin.csrf();
            String previousSession = admin.sessionId();
            assertEquals(200, admin.login("ADMINISTRATOR", administratorPassword).statusCode());
            var csrfCookie = admin.cookies.getCookieStore().getCookies().stream().filter(c -> c.getName().equals("NEVHURAM_SESSION")).findFirst().orElseThrow();
            assertTrue(csrfCookie.isHttpOnly());
            assertNotEquals(previousSession, admin.sessionId(), "Login must rotate the session identifier");
            var session = admin.get("/api/auth/session");
            assertEquals(200, session.statusCode());
            assertEquals("ADMIN", json.readTree(session.body()).get("role").asText());
            assertFalse(session.body().contains("password"));
            assertEquals(200, admin.get("/api/clients").statusCode());
            String clientRequest = json.writeValueAsString(Map.of("name", "Example Construction Client", "phone", "+263 77 123 4567", "email", "contact@example.test", "address", "Harare", "notes", "Initial client record"));
            var clientCreated = admin.post("/api/clients", clientRequest);
            assertEquals(201, clientCreated.statusCode(), clientCreated.body());
            String clientId = json.readTree(clientCreated.body()).get("id").asText();
            assertFalse(clientCreated.body().contains("passwordHash"));
            assertEquals(200, admin.get("/api/clients?query=construction").statusCode());
            assertEquals(200, admin.request("PUT", "/api/clients/" + clientId, clientRequest.replace("Initial client record", "Updated client record"), "application/json", admin.csrf()).statusCode());
            assertEquals(400, admin.get("/api/users?page=-1").statusCode());

            String request = json.writeValueAsString(Map.of("username", "staff.member", "displayName", "Test Staff", "password", staffPassword));
            assertEquals(403, admin.request("POST", "/api/users", request, "application/json", null).statusCode());
            var created = admin.post("/api/users", request);
            assertEquals(201, created.statusCode(), created.body());
            assertFalse(created.body().contains(staffPassword));
            assertFalse(created.body().contains("passwordHash"));
            String staffId = json.readTree(created.body()).get("id").asText();
            assertEquals(409, admin.post("/api/users", request.replace("staff.member", "STAFF.MEMBER")).statusCode());
            assertEquals(400, admin.post("/api/users", json.writeValueAsString(Map.of("username", "invalid", "displayName", "Invalid", "password", "😀".repeat(20)))).statusCode());
            assertEquals(400, admin.post("/api/users", json.writeValueAsString(Map.of("username", "bad name", "displayName", "Invalid", "password", staffPassword))).statusCode());
            assertEquals(409, admin.post("/api/users/" + administrator.id() + "/deactivate", "{}").statusCode());
            String projectRequest = json.writeValueAsString(Map.of("projectReference", "NVB-001", "name", "Example Construction Project", "clientId", clientId,
                "siteLocation", "Harare", "workDescription", "Initial project work", "responsibleStaffId", staffId, "startDate", "2026-01-01", "targetCompletionDate", "2026-12-31", "status", "PLANNED"));
            var projectCreated = admin.post("/api/projects", projectRequest);
            assertEquals(201, projectCreated.statusCode(), projectCreated.body());
            String projectId = json.readTree(projectCreated.body()).get("id").asText();
            assertEquals(200, admin.get("/api/projects?query=NVB-001&status=PLANNED").statusCode());
            assertEquals(400, admin.post("/api/projects", projectRequest.replace("2026-12-31", "2025-12-31")).statusCode());

            assertEquals(200, staff.login("staff.member", staffPassword).statusCode());
            assertEquals(200, staff.get("/api/auth/session").statusCode());
            assertEquals(403, staff.get("/api/users").statusCode());
            assertEquals(403, staff.post("/api/users", request).statusCode());
            assertEquals(403, staff.post("/api/users/" + administrator.id() + "/deactivate", "{}").statusCode());
            assertEquals(403, staff.get("/api/clients").statusCode());
            assertEquals(403, staff.get("/api/projects").statusCode());
            assertEquals(204, admin.post("/api/projects/" + projectId + "/archive", "{}").statusCode());
            assertEquals(204, admin.post("/api/clients/" + clientId + "/archive", "{}").statusCode());
            assertEquals(404, admin.get("/api/clients/" + UUID.randomUUID()).statusCode());
            assertEquals(204, admin.post("/api/users/" + staffId + "/deactivate", "{}").statusCode());
            assertEquals(401, staff.get("/api/auth/session").statusCode(), "Deactivation must revoke an existing session on its next request");
            assertEquals(401, staff.login("staff.member", staffPassword).statusCode());
            assertFalse(repository.findByUsername("staff.member").orElseThrow().isActive());
            assertEquals(2, repository.count(), "Deactivation must preserve historical identity");
            var listed = admin.get("/api/users");
            assertEquals(200, listed.statusCode());
            assertFalse(listed.body().contains("password"));
            assertEquals(403, admin.request("POST", "/api/auth/logout", null, null, null).statusCode());
            assertEquals(204, admin.post("/api/auth/logout", "{}").statusCode());
            assertEquals(401, admin.get("/api/auth/session").statusCode());
        }
    }
}
