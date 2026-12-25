package com.nevhuram.management;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.autoconfigure.SpringBootApplication;
@SpringBootApplication
public class NevhuramManagementApplication {
    public static void main(String[] args) {
        boolean bootstrap = java.util.Arrays.asList(args).contains("--app.bootstrap-admin=true");
        var application = new SpringApplication(NevhuramManagementApplication.class);
        if (bootstrap) application.setWebApplicationType(WebApplicationType.NONE);
        var context = application.run(args);
        if (bootstrap) { context.close(); }
    }
}
