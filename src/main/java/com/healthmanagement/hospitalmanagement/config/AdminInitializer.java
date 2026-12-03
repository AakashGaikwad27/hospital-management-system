package com.healthmanagement.hospitalmanagement.config;

import com.healthmanagement.hospitalmanagement.Enum.role;
import com.healthmanagement.hospitalmanagement.Enum.userstatus;
import com.healthmanagement.hospitalmanagement.entity.User;
import com.healthmanagement.hospitalmanagement.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Locale;

@Slf4j
@Component
@RequiredArgsConstructor
public class AdminInitializer implements CommandLineRunner {

    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    @Value("${admin.bootstrap.enabled:false}")
    private boolean enabled;

    @Value("${admin.firstname:System}")
    private String firstname;

    @Value("${admin.lastname:Administrator}")
    private String lastname;

    @Value("${admin.email:}")
    private String email;

    @Value("${admin.password:}")
    private String password;

    @Value("${admin.mobile:}")
    private String mobile;

    @Override
    @Transactional
    public void run(String... args) {

        if (!enabled) {
            return;
        }

        if (userRepository.existsByRole(role.ADMIN)) {

            log.info("Administrator account already exists");

            return;
        }

        String normalizedEmail =
                email.trim().toLowerCase(Locale.ROOT);

        String normalizedMobile = mobile.trim();

        validateCredentials(
                normalizedEmail,
                normalizedMobile
        );

        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {

            throw new IllegalStateException(
                    "Administrator email is already registered");
        }

        if (userRepository.existsByMobile(normalizedMobile)) {

            throw new IllegalStateException(
                    "Administrator mobile number is already registered");
        }

        User admin = new User();

        admin.setFirstname(firstname.trim());

        admin.setLastname(lastname.trim());

        admin.setEmail(normalizedEmail);

        admin.setMobile(normalizedMobile);

        admin.setPassword(passwordEncoder.encode(password));

        admin.setRole(role.ADMIN);

        admin.setStatus(userstatus.ACTIVE);

        admin.setEmailverified(true);

        admin.setFailedloginattempts(0);

        admin.setPasswordchangedat(LocalDateTime.now());

        userRepository.save(admin);

        log.info("Administrator account initialized successfully");
    }

    private void validateCredentials(
            String normalizedEmail,
            String normalizedMobile) {

        if (firstname.isBlank() || firstname.length() > 50
                || lastname.isBlank() || lastname.length() > 50) {

            throw new IllegalStateException(
                    "Invalid administrator name");
        }

        if (normalizedEmail.length() > 255
                || !normalizedEmail.matches(
                "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {

            throw new IllegalStateException(
                    "Invalid administrator email");
        }

        if (password.isBlank()
                || password.length() < 12
                || password.length() > 64
                || password.getBytes(StandardCharsets.UTF_8).length > 72) {

            throw new IllegalStateException(
                    "Invalid administrator password");
        }

        if (!normalizedMobile.matches("^[6-9][0-9]{9}$")) {

            throw new IllegalStateException(
                    "Invalid administrator mobile number");
        }
    }
}