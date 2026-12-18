package com.novastack.promptpulse.mcpserver;

import javax.sql.DataSource;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class PromptPulseMcpServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(PromptPulseMcpServerApplication.class, args);
    }

    @Bean
    CommandLineRunner checkDb(DataSource dataSource) {
        return args -> {
            try (var conn = dataSource.getConnection()) {
                System.out.println("Connected to: " + conn.getMetaData().getURL());
            }
        };
    }
}