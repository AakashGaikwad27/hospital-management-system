package com.healthmanagement.hospitalmanagement.service;

import com.healthmanagement.hospitalmanagement.Enum.role;
import com.healthmanagement.hospitalmanagement.Exception.BusinessRuleException;
import com.healthmanagement.hospitalmanagement.Exception.DuplicateResourceException;
import com.healthmanagement.hospitalmanagement.Exception.ResourceNotFound;
import com.healthmanagement.hospitalmanagement.dto.PatientMapper;
import com.healthmanagement.hospitalmanagement.dto.PatientRequest;
import com.healthmanagement.hospitalmanagement.dto.PatientResponse;
import com.healthmanagement.hospitalmanagement.dto.UserResponse;
import com.healthmanagement.hospitalmanagement.entity.Patient;
import com.healthmanagement.hospitalmanagement.entity.User;
import com.healthmanagement.hospitalmanagement.repository.PatientRepository;
import com.healthmanagement.hospitalmanagement.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import com.healthmanagement.hospitalmanagement.Enum.patientstatus;
import com.healthmanagement.hospitalmanagement.dto.PatientStatusRequest;
import com.healthmanagement.hospitalmanagement.dto.PatientProfileUpdateRequest;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PatientService {

    private final PatientRepository pe;
    private final PatientMapper pm;
    private final UserRepository userRepository;

    @Transactional
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST')")
    public PatientResponse add(PatientRequest pnt) {

        validateDuplicates(pnt, null);

        Patient patient = pm.toEntity(pnt);

        Patient savedPatient = pe.save(patient);

        log.info("Patient added successfully with ID: {}", savedPatient.getId());

        return pm.toResponse(savedPatient);
    }

    @PreAuthorize("hasRole('ADMIN')")
    public List<PatientResponse> getall() {

        log.info("Fetching all patients");

        return pe.findAll()
                .stream()
                .map(pm::toResponse)
                .toList();
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    @PreAuthorize("hasRole('ADMIN')")
    public PatientResponse updateProfile(
            Long id,
            PatientProfileUpdateRequest request) {

        Patient patient = findPatientByIdForUpdate(id);

        PatientRequest updateRequest = new PatientRequest();

        updateRequest.setPatientcode(request.getPatientcode());
        updateRequest.setFirstname(request.getFirstname());
        updateRequest.setLastname(request.getLastname());
        updateRequest.setAge(request.getAge());
        updateRequest.setGender(request.getGender());
        updateRequest.setMobile(request.getMobile());
        updateRequest.setEmail(request.getEmail());
        updateRequest.setBloodgroup(request.getBloodgroup());
        updateRequest.setAddress(request.getAddress());
        updateRequest.setEmergencycontact(request.getEmergencycontact());
        updateRequest.setAdmitdate(request.getAdmitdate());

        updateRequest.setAadhar(patient.getAadhar());
        updateRequest.setStatus(patient.getStatus());

        validateDuplicates(updateRequest, id);
        validateLinkedPatientContact(patient, updateRequest);

        pm.updatePatientFromRequest(updateRequest, patient);

        Patient updatedPatient = pe.save(patient);

        log.info("Patient {} profile updated successfully", id);

        return pm.toResponse(updatedPatient);
    }

    @PreAuthorize("hasRole('ADMIN')")
    public PatientResponse getid(Long id) {

        log.info("Fetching patient with ID: {}", id);

        Patient patient = findPatientById(id);

        return pm.toResponse(patient);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    @PreAuthorize("hasRole('ADMIN')")
    public PatientResponse update(PatientRequest request, Long id) {

        log.info("Updating patient with ID: {}", id);

        Patient patient = findPatientByIdForUpdate(id);

        validateDuplicates(request, id);

        validateLinkedPatientContact(patient, request);

        pm.updatePatientFromRequest(request, patient);

        Patient updatedPatient = pe.save(patient);

        log.info("Patient updated successfully with ID: {}", id);

        return pm.toResponse(updatedPatient);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    @PreAuthorize("hasRole('ADMIN')")
    public String delete(Long id) {

        log.info("Deleting patient with ID: {}", id);

        Patient patient = findPatientByIdForUpdate(id);

        if (patient.getUser() != null) {

            throw new BusinessRuleException(
                    "Cannot delete a patient with a linked user account"
            );
        }

        pe.delete(patient);

        log.info("Patient deleted successfully with ID: {}", id);

        return "Patient deleted successfully";
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    @PreAuthorize("hasRole('ADMIN')")
    public PatientResponse linkUserAccount(Long patientId, Long userId) {

        User user = findUserByIdForUpdate(userId);

        if (user.getRole() != role.PATIENT) {

            throw new BusinessRuleException(
                    "Only PATIENT user accounts can be linked to patient profiles"
            );
        }

        Patient patient = findPatientByIdForUpdate(patientId);

        if (patient.getUser() != null
                && !patient.getUser().getId().equals(userId)) {

            throw new BusinessRuleException(
                    "Patient already has a linked user account"
            );
        }

        validateAccountContactMatch(patient, user);

        if (patient.getUser() != null
                && patient.getUser().getId().equals(userId)) {

            return pm.toResponse(patient);
        }

        if (pe.existsByUser_Id(userId)) {

            throw new DuplicateResourceException(
                    "User account is already linked to another patient"
            );
        }

        patient.setUser(user);

        Patient updatedPatient = pe.save(patient);

        log.info(
                "User account {} linked successfully to patient {}",
                userId,
                patientId
        );

        return pm.toResponse(updatedPatient);
    }

    @PreAuthorize("hasRole('PATIENT')")
    public PatientResponse getCurrentPatient() {

        User user = getAuthenticatedUser();

        if (user.getRole() != role.PATIENT) {

            throw new BusinessRuleException(
                    "Authenticated account is not a patient account"
            );
        }

        Patient patient = pe.findByUser_Id(user.getId())
                .orElseThrow(() -> new ResourceNotFound(
                        "No patient profile is linked to this account"
                ));

        return pm.toResponse(patient);
    }

    @PreAuthorize("hasRole('ADMIN')")
    public UserResponse getPatientAccount(Long patientId) {

        Patient patient = findPatientById(patientId);

        User user = patient.getUser();

        if (user == null) {

            throw new ResourceNotFound(
                    "No user account is linked to patient ID: " + patientId
            );
        }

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

    @Transactional(isolation = Isolation.READ_COMMITTED)
    @PreAuthorize("hasRole('ADMIN')")
    public PatientResponse updateStatus(
            Long id,
            PatientStatusRequest request) {

        Patient patient = findPatientByIdForUpdate(id);

        patientstatus previousStatus = patient.getStatus();

        patient.setStatus(request.status());

        Patient updatedPatient = pe.save(patient);

        log.info(
                "Patient {} status changed from {} to {}",
                id,
                previousStatus,
                request.status()
        );

        return pm.toResponse(updatedPatient);
    }

    private Patient findPatientById(Long id) {

        return pe.findById(id)
                .orElseThrow(() -> new ResourceNotFound(
                        "Patient not found with ID: " + id
                ));
    }

    private Patient findPatientByIdForUpdate(Long id) {

        return pe.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFound(
                        "Patient not found with ID: " + id
                ));
    }

    private User findUserByIdForUpdate(Long id) {

        return userRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFound(
                        "User not found with ID: " + id
                ));
    }

    private User getAuthenticatedUser() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {

            throw new AuthenticationCredentialsNotFoundException(
                    "Authentication required"
            );
        }

        return userRepository.findByEmailIgnoreCase(authentication.getName())
                .orElseThrow(() -> new ResourceNotFound(
                        "Authenticated user not found"
                ));
    }

    private void validateAccountContactMatch(
            Patient patient,
            User user) {

        if (!patient.getEmail().trim()
                .equalsIgnoreCase(user.getEmail().trim())) {

            throw new BusinessRuleException(
                    "Patient email and user account email must match"
            );
        }

        if (!String.valueOf(patient.getMobile())
                .equals(user.getMobile().trim())) {

            throw new BusinessRuleException(
                    "Patient mobile number and user account mobile number must match"
            );
        }
    }

    private void validateLinkedPatientContact(
            Patient patient,
            PatientRequest request) {

        if (patient.getUser() == null) {
            return;
        }

        if (!patient.getEmail().trim()
                .equalsIgnoreCase(request.getEmail().trim())) {

            throw new BusinessRuleException(
                    "Cannot change the email of a linked patient directly"
            );
        }

        if (!patient.getMobile().equals(request.getMobile())) {

            throw new BusinessRuleException(
                    "Cannot change the mobile number of a linked patient directly"
            );
        }
    }

    private void validateDuplicates(PatientRequest request, Long id) {

        pe.findByPatientcode(request.getPatientcode())
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new DuplicateResourceException(
                            "Patient code already exists"
                    );
                });

        pe.findByEmail(request.getEmail())
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new DuplicateResourceException(
                            "Email already exists"
                    );
                });

        pe.findByMobile(request.getMobile())
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new DuplicateResourceException(
                            "Mobile number already exists"
                    );
                });

        pe.findByAadhar(request.getAadhar())
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new DuplicateResourceException(
                            "Aadhaar number already exists"
                    );
                });
    }
}