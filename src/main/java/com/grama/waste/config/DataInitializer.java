package com.grama.waste.config;

import com.grama.waste.entity.User;
import com.grama.waste.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (!userRepository.existsByEmail("admin@grama.gov.in")) {
            User admin = User.builder()
                .name("BBMP Admin")
                .email("admin@grama.gov.in")
                .password(passwordEncoder.encode("admin123"))
                .phone("9876543210")
                .address("BBMP Head Office, Bengaluru")
                .role(User.Role.ADMIN)
                .enabled(true)
                .build();
            userRepository.save(admin);
            log.info("Default admin created: admin@grama.gov.in / admin123");
        }
    }
}
