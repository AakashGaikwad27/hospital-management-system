package com.healthmanagement.hospitalmanagement.service;

import com.healthmanagement.hospitalmanagement.Enum.role;
import com.healthmanagement.hospitalmanagement.Enum.userstatus;
import com.healthmanagement.hospitalmanagement.Exception.DuplicateResourceException;
import com.healthmanagement.hospitalmanagement.Exception.InvalidPasswordException;
import com.healthmanagement.hospitalmanagement.dto.AuthResponse;
import com.healthmanagement.hospitalmanagement.dto.LoginRequest;
import com.healthmanagement.hospitalmanagement.dto.RegisterRequest;
import com.healthmanagement.hospitalmanagement.dto.UserResponse;
import com.healthmanagement.hospitalmanagement.entity.User;
import com.healthmanagement.hospitalmanagement.repository.UserRepository;
import com.healthmanagement.hospitalmanagement.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    private final AuthenticationManager authenticationManager;

    private final JwtService jwtService;

    @Transactional
    public UserResponse register(RegisterRequest request) {

        String email = normalizeEmail(request.getEmail());

        String mobile = request.getMobile().trim();

        if (userRepository.existsByEmailIgnoreCase(email)) {

            throw new DuplicateResourceException(
                    "Email already registered");
        }

        if (userRepository.existsByMobile(mobile)) {

            throw new DuplicateResourceException(
                    "Mobile number already registered");
        }

        validatePassword(request.getPassword());

        User user = new User();

        user.setFirstname(request.getFirstname().trim());

        user.setLastname(request.getLastname().trim());

        user.setEmail(email);

        user.setMobile(mobile);

        user.setPassword(
                passwordEncoder.encode(request.getPassword()));

        user.setRole(role.PATIENT);

        user.setStatus(userstatus.PENDING_VERIFICATION);

        user.setEmailverified(false);

        user.setFailedloginattempts(0);

        user.setPasswordchangedat(LocalDateTime.now());

        User savedUser = userRepository.save(user);

        return mapToUserResponse(savedUser);
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {

        String email = normalizeEmail(request.getEmail());

        validatePasswordLength(request.getPassword());

        Authentication authentication =
                authenticationManager.authenticate(
                        new UsernamePasswordAuthenticationToken(
                                email,
                                request.getPassword()
                        )
                );

        UserDetails userDetails =
                (UserDetails) authentication.getPrincipal();

        User user = userRepository
                .findByEmailIgnoreCase(userDetails.getUsername())
                .orElseThrow(() ->
                        new org.springframework.security
                                .authentication.BadCredentialsException(
                                "Invalid email or password"));

        user.setLastlogin(LocalDateTime.now());

        user.setFailedloginattempts(0);

        user.setLockuntil(null);

        User savedUser = userRepository.save(user);

        String token = jwtService.generateToken(userDetails);

        return new AuthResponse(
                token,
                "Bearer",
                jwtService.getExpirationTime() / 1000,
                mapToUserResponse(savedUser)
        );
    }

    private UserResponse mapToUserResponse(User user) {

        return new UserResponse(
                user.getId(),
                user.getFirstname(),
                user.getLastname(),
                user.getEmail(),
                user.getMobile(),
                user.getRole(),
                user.getStatus(),
                user.isEmailverified(),
                user.getLastlogin(),
                user.getCreatedat()
        );
    }

    private String normalizeEmail(String email) {

        return email.trim().toLowerCase(Locale.ROOT);
    }

    private void validatePassword(String password) {
        if (password == null || password.length() < 12) {
            throw new InvalidPasswordException(
                    "Password must contain at least 12 characters"
            );
        }

        validatePasswordLength(password);
    }

    private void validatePasswordLength(String password) {
        if (password == null || password.isBlank()) {
            throw new InvalidPasswordException(
                    "Password is required"
            );
        }

        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new InvalidPasswordException(
                    "Password must not exceed 72 bytes"
            );
        }
    }
}