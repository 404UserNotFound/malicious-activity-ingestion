package com.secops.cli;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.ExitCodeGenerator;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;
import picocli.CommandLine;

@Component
public class CliRunner implements CommandLineRunner, ExitCodeGenerator {

    private final IngestionCommand ingestionCommand;
    private final ApplicationContext applicationContext;
    private int exitCode;

    public CliRunner(IngestionCommand ingestionCommand, ApplicationContext applicationContext) {
        this.ingestionCommand = ingestionCommand;
        this.applicationContext = applicationContext;
    }

    @Override
    public void run(String... args) throws Exception {
        // Only run CLI if arguments are provided and not in server mode
        if (args.length > 0 && !args[0].equals("--server")) {
            CommandLine commandLine = new CommandLine(ingestionCommand);
            exitCode = commandLine.execute(args);
            SpringApplication.exit(applicationContext, () -> exitCode);
            System.exit(exitCode);
        }
    }

    @Override
    public int getExitCode() {
        return exitCode;
    }
}
