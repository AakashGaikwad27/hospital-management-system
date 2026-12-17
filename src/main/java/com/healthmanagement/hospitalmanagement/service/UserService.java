package com.healthmanagement.hospitalmanagement.service;

import com.healthmanagement.hospitalmanagement.Enum.role;
import com.healthmanagement.hospitalmanagement.Enum.userstatus;
import com.healthmanagement.hospitalmanagement.Exception.ResourceNotFound;
import com.healthmanagement.hospitalmanagement.Exception.DuplicateResourceException;
import com.healthmanagement.hospitalmanagement.Exception.InvalidPasswordException;
import com.healthmanagement.hospitalmanagement.Exception.BusinessRuleException;
import com.healthmanagement.hospitalmanagement.dto.*;
import com.healthmanagement.hospitalmanagement.entity.User;
import com.healthmanagement.hospitalmanagement.entity.EmailVerificationToken;
import com.healthmanagement.hospitalmanagement.repository.UserRepository;
import com.healthmanagement.hospitalmanagement.repository.PatientRepository;
import com.healthmanagement.hospitalmanagement.repository.DoctorRepository;
import com.healthmanagement.hospitalmanagement.repository.EmailVerificationTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final EmailVerificationTokenRepository tokenRepository;

    @PreAuthorize("isAuthenticated()")
    public UserResponse getCurrentUser() {
        return mapToUserResponse(getAuthenticatedUser());
    }

    @PreAuthorize("hasRole('ADMIN')")
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(this::mapToUserResponse)
                .toList();
    }

    @PreAuthorize("hasRole('ADMIN')")
    public UserResponse getUserById(Long id) {
        return mapToUserResponse(findUserById(id));
    }

    @PreAuthorize("hasRole('ADMIN')")
    public List<UserResponse> getUsersByRole(role role) {
        return userRepository.findByRole(role)
                .stream()
                .map(this::mapToUserResponse)
                .toList();
    }

    @PreAuthorize("hasRole('ADMIN')")
    public List<UserResponse> getUsersByStatus(userstatus status) {
        return userRepository.findByStatus(status)
                .stream()
                .map(this::mapToUserResponse)
                .toList();
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public UserResponse registerStaff(StaffRegisterRequest request) {

        if (request.getRole() != role.DOCTOR
                && request.getRole() != role.RECEPTIONIST) {

            throw new BusinessRuleException(
                    "Only DOCTOR and RECEPTIONIST accounts can be created");
        }

        String email = request.getEmail()
                .trim()
                .toLowerCase(Locale.ROOT);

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

        user.setRole(request.getRole());
        user.setStatus(userstatus.PENDING_VERIFICATION);
        user.setEmailverified(false);
        user.setFailedloginattempts(0);
        user.setPasswordchangedat(LocalDateTime.now());

        return mapToUserResponse(userRepository.save(user));
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    @PreAuthorize("isAuthenticated()")
    public UserResponse updateCurrentUserProfile(
            UserProfileUpdateRequest request) {

        User user = getAuthenticatedUserForUpdate();

        String mobile = request.getMobile().trim();

        if (!user.getMobile().equals(mobile)
                && isProfileLinked(user)) {

            throw new BusinessRuleException(
                    "Mobile number of a linked account cannot be changed directly");
        }

        userRepository.findByMobile(mobile)
                .filter(existingUser ->
                        !existingUser.getId().equals(user.getId()))
                .ifPresent(existingUser -> {
                    throw new DuplicateResourceException(
                            "Mobile number already registered");
                });

        user.setFirstname(request.getFirstname().trim());
        user.setLastname(request.getLastname().trim());
        user.setMobile(mobile);

        return mapToUserResponse(userRepository.save(user));
    }

    @PreAuthorize("hasRole('ADMIN')")
    public List<UserResponse> getPendingVerificationUsers() {

        return userRepository
                .findByStatus(userstatus.PENDING_VERIFICATION)
                .stream()
                .map(this::mapToUserResponse)
                .toList();
    }

    @PreAuthorize("hasRole('ADMIN')")
    public EmailVerificationStatusResponse getVerificationStatus(
            Long id) {

        User user = findUserById(id);

        boolean profileLinked = isProfileLinked(user);

        boolean eligibleForActivation =
                user.getRole() != role.ADMIN
                        && user.getStatus()
                        == userstatus.PENDING_VERIFICATION
                        && user.isEmailverified()
                        && hasRequiredProfile(user)
                        && !isCurrentlyLocked(user);

        LocalDateTime verifiedAt = tokenRepository
                .findFirstByUser_IdAndUsedatIsNotNullOrderByUsedatDesc(
                        user.getId())
                .map(EmailVerificationToken::getUsedat)
                .orElse(null);

        return new EmailVerificationStatusResponse(
                user.getId(),
                user.getEmail(),
                user.getRole(),
                user.getStatus(),
                user.isEmailverified(),
                profileLinked,
                eligibleForActivation,
                verifiedAt
        );
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    @PreAuthorize("hasRole('ADMIN')")
    public UserResponse activateUser(Long id) {

        User user = findUserByIdForUpdate(id);

        if (user.getRole() == role.ADMIN) {
            throw new BusinessRuleException(
                    "Administrator accounts cannot be activated using this operation");
        }

        if (user.getStatus()
                != userstatus.PENDING_VERIFICATION) {

            throw new BusinessRuleException(
                    "Only pending verification accounts can be activated");
        }

        validateActivationRequirements(user);

        user.invalidateTokens();
        user.setStatus(userstatus.ACTIVE);
        user.setFailedloginattempts(0);
        user.setLockuntil(null);

        return mapToUserResponse(userRepository.save(user));
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    @PreAuthorize("hasRole('ADMIN')")
    public UserResponse updateUserStatus(
            Long id,
            UserStatusUpdateRequest request) {

        User user = findUserByIdForUpdate(id);

        userstatus newStatus = request.getStatus();

        if (newStatus != userstatus.ACTIVE
                && newStatus != userstatus.INACTIVE
                && newStatus != userstatus.SUSPENDED) {

            throw new BusinessRuleException(
                    "Invalid account status for this operation");
        }

        if (user.getRole() == role.ADMIN) {
            throw new BusinessRuleException(
                    "Administrator account status cannot be modified");
        }

        if (user.getStatus() == newStatus) {
            return mapToUserResponse(user);
        }

        if (user.getStatus() == userstatus.LOCKED) {
            throw new BusinessRuleException(
                    "Locked accounts must be unlocked first");
        }

        if (user.getStatus()
                == userstatus.PENDING_VERIFICATION) {

            throw new BusinessRuleException(
                    "Pending accounts must complete the activation process");
        }

        if (newStatus == userstatus.ACTIVE) {
            validateActivationRequirements(user);
        }

        user.invalidateTokens();
        user.setStatus(newStatus);
        user.setFailedloginattempts(0);
        user.setLockuntil(null);

        return mapToUserResponse(userRepository.save(user));
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    @PreAuthorize("hasRole('ADMIN')")
    public UserResponse unlockUser(Long id) {

        User user = findUserByIdForUpdate(id);

        if (user.getRole() == role.ADMIN) {
            throw new BusinessRuleException(
                    "Administrator accounts require a separate recovery process");
        }

        if (user.getStatus() == userstatus.SUSPENDED
                || user.getStatus() == userstatus.INACTIVE) {

            throw new BusinessRuleException(
                    "Suspended or inactive accounts cannot be unlocked");
        }

        if (user.getStatus() != userstatus.LOCKED
                && user.getLockuntil() == null
                && user.getFailedloginattempts() == 0) {

            throw new BusinessRuleException(
                    "Account is not locked");
        }

        user.setFailedloginattempts(0);
        user.setLockuntil(null);

        user.invalidateTokens();
        if (user.getStatus() == userstatus.LOCKED) {
            user.setStatus(userstatus.PENDING_VERIFICATION);
        }

        return mapToUserResponse(userRepository.save(user));
    }

    @PreAuthorize("hasRole('ADMIN')")
    public UserStatisticsResponse getUserStatistics() {

        return new UserStatisticsResponse(

                userRepository.count(),

                userRepository.countByRole(role.ADMIN),
                userRepository.countByRole(role.DOCTOR),
                userRepository.countByRole(role.PATIENT),
                userRepository.countByRole(role.RECEPTIONIST),

                userRepository.countByStatus(userstatus.ACTIVE),
                userRepository.countByStatus(userstatus.INACTIVE),
                userRepository.countByStatus(userstatus.SUSPENDED),
                userRepository.countByStatus(userstatus.LOCKED),
                userRepository.countByStatus(
                        userstatus.PENDING_VERIFICATION),

                userRepository.countByEmailverifiedTrue(),
                userRepository.countByEmailverifiedFalse()
        );
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    @PreAuthorize("isAuthenticated()")
    public void changePassword(ChangePasswordRequest request) {

        User user = getAuthenticatedUserForUpdate();

        String currentPassword = request.getCurrentpassword();
        String newPassword = request.getNewpassword();
        String confirmPassword = request.getConfirmpassword();

        if (currentPassword == null
                || currentPassword.isBlank()
                || currentPassword.length() > 64
                || currentPassword.getBytes(
                StandardCharsets.UTF_8).length > 72) {

            throw new InvalidPasswordException(
                    "Invalid current password");
        }

        if (!passwordEncoder.matches(
                currentPassword, user.getPassword())) {

            throw new InvalidPasswordException(
                    "Current password is incorrect");
        }

        validatePassword(newPassword);

        if (!newPassword.equals(confirmPassword)) {
            throw new InvalidPasswordException(
                    "New password and confirm password do not match");
        }

        if (passwordEncoder.matches(
                newPassword, user.getPassword())) {

            throw new InvalidPasswordException(
                    "New password must be different from current password");
        }

        user.invalidateTokens();
        user.setPassword(passwordEncoder.encode(newPassword));
        user.setPasswordchangedat(LocalDateTime.now());
        user.setFailedloginattempts(0);

        userRepository.save(user);
    }

    private void validateActivationRequirements(User user) {

        if (!user.isEmailverified()) {
            throw new BusinessRuleException(
                    "Email verification is required before activation");
        }

        if (isCurrentlyLocked(user)) {
            throw new BusinessRuleException(
                    "Account is currently locked");
        }

        if (!hasRequiredProfile(user)) {
            throw new BusinessRuleException(
                    "A matching profile must be linked before account activation");
        }
    }

    private boolean hasRequiredProfile(User user) {

        return switch (user.getRole()) {

            case PATIENT -> patientRepository
                    .findByUser_Id(user.getId())
                    .map(patient ->
                            patient.getEmail().trim()
                                    .equalsIgnoreCase(user.getEmail().trim())
                                    && String.valueOf(patient.getMobile())
                                    .equals(user.getMobile().trim()))
                    .orElse(false);

            case DOCTOR -> doctorRepository
                    .findByUser_Id(user.getId())
                    .map(doctor ->
                            doctor.getEmail().trim()
                                    .equalsIgnoreCase(user.getEmail().trim())
                                    && doctor.getMobile().trim()
                                    .equals(user.getMobile().trim()))
                    .orElse(false);

            case RECEPTIONIST -> true;

            case ADMIN -> false;
        };
    }

    private boolean isProfileLinked(User user) {

        return switch (user.getRole()) {

            case PATIENT ->
                    patientRepository.existsByUser_Id(user.getId());

            case DOCTOR ->
                    doctorRepository.existsByUser_Id(user.getId());

            case RECEPTIONIST, ADMIN -> false;
        };
    }

    private boolean isCurrentlyLocked(User user) {

        return user.getStatus() == userstatus.LOCKED
                || (user.getLockuntil() != null
                && user.getLockuntil().isAfter(LocalDateTime.now()));
    }

    private User findUserById(Long id) {

        return userRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFound(
                                "User not found with ID: " + id));
    }

    private User findUserByIdForUpdate(Long id) {

        return userRepository.findByIdForUpdate(id)
                .orElseThrow(() ->
                        new ResourceNotFound(
                                "User not found with ID: " + id));
    }

    private String getAuthenticatedEmail() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {

            throw new AuthenticationCredentialsNotFoundException(
                    "Authentication required");
        }

        return authentication.getName();
    }

    private User getAuthenticatedUser() {

        return userRepository
                .findByEmailIgnoreCase(getAuthenticatedEmail())
                .orElseThrow(() ->
                        new ResourceNotFound(
                                "Authenticated user not found"));
    }

    private User getAuthenticatedUserForUpdate() {

        User user = userRepository
                .findByEmailForUpdate(getAuthenticatedEmail())
                .orElseThrow(() ->
                        new ResourceNotFound(
                                "Authenticated user not found"));

        if (user.getStatus() != userstatus.ACTIVE
                || !user.isEmailverified()
                || isCurrentlyLocked(user)) {

            throw new AuthenticationCredentialsNotFoundException(
                    "Account is unavailable");
        }

        return user;
    }

    private void validatePassword(String password) {

        if (password == null || password.isBlank()) {
            throw new InvalidPasswordException(
                    "Password is required");
        }

        if (password.length() < 12 || password.length() > 64) {
            throw new InvalidPasswordException(
                    "Password must contain 12 to 64 characters");
        }

        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new InvalidPasswordException(
                    "Password must not exceed 72 bytes");
        }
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
}
