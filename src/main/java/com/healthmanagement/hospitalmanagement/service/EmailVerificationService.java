package com.healthmanagement.hospitalmanagement.service;

import com.healthmanagement.hospitalmanagement.Enum.userstatus;
import com.healthmanagement.hospitalmanagement.Exception.BusinessRuleException;
import com.healthmanagement.hospitalmanagement.entity.EmailVerificationToken;
import com.healthmanagement.hospitalmanagement.entity.User;
import com.healthmanagement.hospitalmanagement.repository.EmailVerificationTokenRepository;
import com.healthmanagement.hospitalmanagement.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailVerificationService {

    private final UserRepository userRepository;

    private final EmailVerificationTokenRepository tokenRepository;

    private final EmailService emailService;

    private final SecureRandom secureRandom = new SecureRandom();

    @Value("${app.verification.token-expiration-minutes}")
    private int expirationMinutes;

    @Value("${app.verification.resend-cooldown-seconds}")
    private int resendCooldownSeconds;

    @Value("${app.verification.max-requests-per-hour}")
    private int maxRequestsPerHour;

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void requestVerification(String email) {

        String normalizedEmail =
                email.trim().toLowerCase(Locale.ROOT);

        User user = userRepository
                .findByEmailForUpdate(normalizedEmail)
                .orElse(null);

        if (user == null) {
            return;
        }

        if (user.isEmailverified()) {
            return;
        }

        if (user.getStatus() != userstatus.PENDING_VERIFICATION) {
            return;
        }

        LocalDateTime now = LocalDateTime.now();

        if (user.getLockuntil() != null
                && user.getLockuntil().isAfter(now)) {
            return;
        }

        boolean cooldownActive = tokenRepository
                .findFirstByUser_IdOrderByCreatedatDesc(user.getId())
                .map(token -> token.getCreatedat()
                        .plusSeconds(resendCooldownSeconds)
                        .isAfter(now))
                .orElse(false);

        if (cooldownActive) {
            return;
        }

        long recentRequests =
                tokenRepository.countByUser_IdAndCreatedatAfter(
                        user.getId(),
                        now.minusHours(1)
                );

        if (recentRequests >= maxRequestsPerHour) {
            return;
        }

        List<EmailVerificationToken> activeTokens =
                tokenRepository.findActiveTokensByUserId(
                        user.getId(),
                        now
                );

        for (EmailVerificationToken activeToken : activeTokens) {
            activeToken.setRevokedat(now);
        }

        tokenRepository.saveAll(activeTokens);

        String rawToken = generateToken();

        String tokenHash = hashToken(rawToken);

        EmailVerificationToken verificationToken =
                new EmailVerificationToken();

        verificationToken.setUser(user);
        verificationToken.setTokenhash(tokenHash);
        verificationToken.setCreatedat(now);
        verificationToken.setExpiresat(
                now.plusMinutes(expirationMinutes)
        );

        tokenRepository.save(verificationToken);

        String recipientEmail = user.getEmail();
        String firstname = user.getFirstname();

        TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronization() {

                    @Override
                    public void afterCommit() {

                        try {

                            emailService.sendVerificationEmail(
                                    recipientEmail,
                                    firstname,
                                    rawToken
                            );

                        } catch (RuntimeException exception) {

                            log.error(
                                    "Verification email submission failed"
                            );
                        }
                    }
                }
        );

        log.info("Email verification token issued");
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void confirmVerification(String rawToken) {

        if (rawToken == null
                || !rawToken.matches("^[A-Za-z0-9_-]{43}$")) {

            throw new BusinessRuleException(
                    "Invalid or expired verification token"
            );
        }

        String tokenHash = hashToken(rawToken);

        Long userId = tokenRepository
                .findUserIdByTokenhash(tokenHash)
                .orElseThrow(() ->
                        new BusinessRuleException(
                                "Invalid or expired verification token"
                        )
                );

        User user = userRepository
                .findByIdForUpdate(userId)
                .orElseThrow(() ->
                        new BusinessRuleException(
                                "Invalid or expired verification token"
                        )
                );

        EmailVerificationToken token =
                tokenRepository.findByTokenhashForUpdate(tokenHash)
                        .orElseThrow(() ->
                                new BusinessRuleException(
                                        "Invalid or expired verification token"
                                )
                        );

        LocalDateTime now = LocalDateTime.now();

        if (!token.getUser().getId().equals(userId)
                || token.getUsedat() != null
                || token.getRevokedat() != null
                || !token.getExpiresat().isAfter(now)) {

            throw new BusinessRuleException(
                    "Invalid or expired verification token"
            );
        }

        if (user.isEmailverified()
                || user.getStatus() != userstatus.PENDING_VERIFICATION
                || (user.getLockuntil() != null
                && user.getLockuntil().isAfter(now))) {

            throw new BusinessRuleException(
                    "Invalid or expired verification token"
            );
        }

        token.setUsedat(now);

        user.setEmailverified(true);

        tokenRepository.save(token);

        userRepository.save(user);

        List<EmailVerificationToken> remainingTokens =
                tokenRepository.findActiveTokensByUserId(
                        user.getId(),
                        now
                );

        for (EmailVerificationToken remainingToken : remainingTokens) {

            if (!remainingToken.getId().equals(token.getId())) {
                remainingToken.setRevokedat(now);
            }
        }

        tokenRepository.saveAll(remainingTokens);

        log.info("Email verification completed successfully");
    }

    private String generateToken() {

        byte[] randomBytes = new byte[32];

        secureRandom.nextBytes(randomBytes);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);
    }

    private String hashToken(String token) {

        try {

            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hashedBytes = digest.digest(
                    token.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hashedBytes);

        } catch (NoSuchAlgorithmException exception) {

            throw new IllegalStateException(
                    "Unable to process verification token"
            );
        }
    }
}