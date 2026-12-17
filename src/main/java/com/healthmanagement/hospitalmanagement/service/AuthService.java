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
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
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

    @Value("${app.security.max-failed-attempts:5}")
    private int maxFailedAttempts;

    @Value("${app.security.lock-minutes:15}")
    private int lockMinutes;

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

    @Transactional(isolation = Isolation.READ_COMMITTED, noRollbackFor = BadCredentialsException.class)
    public AuthResponse login(LoginRequest request) {

        String email = normalizeEmail(request.getEmail());

        validatePasswordLength(request.getPassword());

        User user = userRepository
                .findByEmailForUpdate(email)
                .orElse(null);

        LocalDateTime attemptTime = LocalDateTime.now();
        if (user != null && user.getStatus() == userstatus.ACTIVE
                && user.getLockuntil() != null
                && !user.getLockuntil().isAfter(attemptTime)) {
            user.setLockuntil(null);
            user.setFailedloginattempts(0);
        }

        Authentication authentication;
        try {
            authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(email, request.getPassword()));
        } catch (BadCredentialsException exception) {
            if (user != null && user.getStatus() == userstatus.ACTIVE
                    && user.isEmailverified()
                    && (user.getLockuntil() == null || !user.getLockuntil().isAfter(attemptTime))) {
                int attempts = user.getFailedloginattempts() + 1;
                user.setFailedloginattempts(attempts);
                if (attempts >= maxFailedAttempts) {
                    user.setLockuntil(attemptTime.plusMinutes(lockMinutes));
                    user.invalidateTokens();
                }
                userRepository.save(user);
            }
            throw exception;
        }

        if (user == null) {

            throw new BadCredentialsException(
                    "Invalid email or password");
        }

        LocalDateTime now = LocalDateTime.now();

        if (user.getStatus() != userstatus.ACTIVE
                || !user.isEmailverified()
                || (user.getLockuntil() != null
                && user.getLockuntil().isAfter(now))) {

            throw new BadCredentialsException(
                    "Invalid credentials or account unavailable");
        }

        UserDetails userDetails =
                (UserDetails) authentication.getPrincipal();

        user.setLastlogin(now);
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

        validatePasswordLength(password);

        if (password.length() < 12) {

            throw new InvalidPasswordException(
                    "Password must contain at least 12 characters");
        }
    }

    private void validatePasswordLength(String password) {

        if (password == null || password.isBlank()) {

            throw new InvalidPasswordException(
                    "Password is required");
        }

        if (password.length() > 64) {

            throw new InvalidPasswordException(
                    "Password must not exceed 64 characters");
        }

        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {

            throw new InvalidPasswordException(
                    "Password must not exceed 72 bytes");
        }
    }
}