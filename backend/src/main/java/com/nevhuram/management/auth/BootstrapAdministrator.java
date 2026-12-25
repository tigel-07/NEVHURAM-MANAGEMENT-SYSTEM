package com.nevhuram.management.auth;

import java.util.Arrays;
import com.nevhuram.management.users.AccountService;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnNotWebApplication;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "app.bootstrap-admin", havingValue = "true")
@ConditionalOnNotWebApplication
public class BootstrapAdministrator implements ApplicationRunner {
    private final AccountService accounts;
    public BootstrapAdministrator(AccountService accounts) { this.accounts = accounts; }
    @Override public void run(ApplicationArguments arguments) {
        var console = System.console();
        if (console == null) throw new IllegalStateException("Bootstrap requires a real interactive console. Run the packaged JAR directly from a terminal.");
        if (accounts.hasAdministrator()) throw new IllegalStateException("An administrator already exists; bootstrap is disabled.");
        char[] password = null;
        char[] confirmation = null;
        try {
            String username = console.readLine("Administrator login name: ");
            String displayName = console.readLine("Administrator display name: ");
            password = console.readPassword("Password (at least 12 characters): ");
            confirmation = console.readPassword("Confirm password: ");
            if (username == null || displayName == null || password == null || confirmation == null) throw new IllegalStateException("Bootstrap cancelled.");
            if (!Arrays.equals(password, confirmation)) throw new IllegalStateException("Passwords do not match.");
            accounts.bootstrap(username, displayName, new String(password));
            console.printf("Administrator created. Start the backend normally to sign in.%n");
        } finally {
            if (password != null) Arrays.fill(password, '\0');
            if (confirmation != null) Arrays.fill(confirmation, '\0');
        }
    }
}
