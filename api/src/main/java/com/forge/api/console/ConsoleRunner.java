package com.forge.api.console;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "forge.console", havingValue = "true")
public class ConsoleRunner implements CommandLineRunner {

    private final ConfigurableApplicationContext context;

    public ConsoleRunner(ConfigurableApplicationContext context) {
        this.context = context;
    }

    @Override
    public void run(String... args) {
        new AppConsole().demarrer();
        int code = SpringApplication.exit(context, () -> 0);
        System.exit(code);
    }
}
