package com.secops;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class MaliciousActivityIngestionApplication {

    public static void main(String[] args) {
        SpringApplication app = new SpringApplication(MaliciousActivityIngestionApplication.class);
        
        // If arguments provided and not --server, runs in CLI mode
        if (args.length > 0 && !args[0].equals("--server")) {
            app.setWebApplicationType(WebApplicationType.NONE);
        }
        
        app.run(args);
    }
}
