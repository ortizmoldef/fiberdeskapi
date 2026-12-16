package com.fiberdesk.api.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class PasswordGenerator {

    @Bean
    public CommandLineRunner generatePasswordHash(
            PasswordEncoder passwordEncoder
    ) {
        return args -> {
            String password = "Temporal123456";

            System.out.println("HASH BCrypt: "
                    + passwordEncoder.encode(password));
        };
    }
}