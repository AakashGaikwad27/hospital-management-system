package com.healthmanagement.hospitalmanagement.service;

import com.healthmanagement.hospitalmanagement.Enum.doctorstatus;
import com.healthmanagement.hospitalmanagement.Enum.departmentstatus;
import com.healthmanagement.hospitalmanagement.Enum.role;
import com.healthmanagement.hospitalmanagement.Exception.BusinessRuleException;
import com.healthmanagement.hospitalmanagement.Exception.DuplicateResourceException;
import com.healthmanagement.hospitalmanagement.Exception.ResourceNotFound;
import com.healthmanagement.hospitalmanagement.dto.DoctorMapper;
import com.healthmanagement.hospitalmanagement.dto.DoctorRequest;
import com.healthmanagement.hospitalmanagement.dto.DoctorResponse;
import com.healthmanagement.hospitalmanagement.dto.DoctorDirectoryResponse;
import com.healthmanagement.hospitalmanagement.dto.UserResponse;
import com.healthmanagement.hospitalmanagement.entity.Doctor;
import com.healthmanagement.hospitalmanagement.entity.User;
import com.healthmanagement.hospitalmanagement.repository.DepartmentRepository;
import com.healthmanagement.hospitalmanagement.repository.DoctorRepository;
import com.healthmanagement.hospitalmanagement.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@PreAuthorize("hasRole('ADMIN')")
public class DoctorService {

    private final DoctorRepository dr;
    private final DoctorMapper dm;
    private final DepartmentRepository departmentRepository;
    private final UserRepository userRepository;

    @Transactional
    public DoctorResponse add(DoctorRequest request) {

        validateDuplicates(request, null);

        Doctor doctor = dm.toEntity(request);

        validateAvailability(doctor);

        return dm.toResponse(dr.save(doctor));
    }

    public List<DoctorResponse> getall() {

        return dr.findAll()
                .stream()
                .map(dm::toResponse)
                .toList();
    }

    public DoctorResponse getid(Long id) {

        return dm.toResponse(findDoctorById(id));
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public DoctorResponse update(DoctorRequest request, Long id) {

        Doctor doctor = findDoctorByIdForUpdate(id);

        validateDuplicates(request, id);

        validateHeadDoctorStatus(id, request.getDoctorstatus());

        validateLinkedDoctorContact(doctor, request);

        dm.updateDoctorFromRequest(request, doctor);

        validateAvailability(doctor);

        return dm.toResponse(dr.save(doctor));
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public String delete(Long id) {

        Doctor doctor = findDoctorByIdForUpdate(id);

        validateHeadDoctorStatus(id, doctorstatus.INACTIVE);

        doctor.setDoctorstatus(doctorstatus.INACTIVE);
        doctor.setAvailable(false);

        dr.save(doctor);

        return "Doctor deactivated successfully";
    }

    public List<DoctorResponse> searchByName(String name) {

        return dr.findByFirstnameContainingIgnoreCaseOrLastnameContainingIgnoreCase(
                        name.trim(), name.trim()
                )
                .stream()
                .map(dm::toResponse)
                .toList();
    }

    public List<DoctorResponse> getBySpecialization(String specialization) {

        return dr.findBySpecializationIgnoreCase(specialization.trim())
                .stream()
                .map(dm::toResponse)
                .toList();
    }

    public List<DoctorResponse> getByStatus(doctorstatus status) {

        return dr.findByDoctorstatus(status)
                .stream()
                .map(dm::toResponse)
                .toList();
    }

    public List<DoctorResponse> getAvailableDoctors() {

        return dr.findByAvailableTrueAndDoctorstatus(doctorstatus.ACTIVE)
                .stream()
                .filter(doctor ->
                        doctor.getDepartment() == null
                                || doctor.getDepartment().getStatus()
                                == departmentstatus.ACTIVE
                )
                .map(dm::toResponse)
                .toList();
    }

    public List<DoctorResponse> getByExperience(Integer experience) {

        return dr.findByExperienceGreaterThanEqual(experience)
                .stream()
                .map(dm::toResponse)
                .toList();
    }

    public List<DoctorResponse> sortByExperience() {

        return dr.findAllByOrderByExperienceDesc()
                .stream()
                .map(dm::toResponse)
                .toList();
    }

    public List<DoctorResponse> sortByFee() {

        return dr.findAllByOrderByConsultationfeeAsc()
                .stream()
                .map(dm::toResponse)
                .toList();
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    @PreAuthorize("hasRole('ADMIN')")
    public DoctorResponse linkUserAccount(Long doctorId, Long userId) {

        User user = findUserByIdForUpdate(userId);

        if (user.getRole() != role.DOCTOR) {

            throw new BusinessRuleException(
                    "Only DOCTOR user accounts can be linked to doctor profiles"
            );
        }

        Doctor doctor = findDoctorByIdForUpdate(doctorId);

        if (doctor.getUser() != null
                && !doctor.getUser().getId().equals(userId)) {

            throw new BusinessRuleException(
                    "Doctor already has a linked user account"
            );
        }

        validateAccountContactMatch(doctor, user);

        if (doctor.getUser() != null
                && doctor.getUser().getId().equals(userId)) {

            return dm.toResponse(doctor);
        }

        if (dr.existsByUser_Id(userId)) {

            throw new DuplicateResourceException(
                    "User account is already linked to another doctor"
            );
        }

        doctor.setUser(user);

        return dm.toResponse(dr.save(doctor));
    }

    @PreAuthorize("hasRole('DOCTOR')")
    public DoctorResponse getCurrentDoctor() {

        User user = getAuthenticatedUser();

        if (user.getRole() != role.DOCTOR) {

            throw new BusinessRuleException(
                    "Authenticated account is not a doctor account"
            );
        }

        Doctor doctor = dr.findByUser_Id(user.getId())
                .orElseThrow(() -> new ResourceNotFound(
                        "No doctor profile is linked to this account"
                ));

        return dm.toResponse(doctor);
    }

    @PreAuthorize("hasRole('ADMIN')")
    public UserResponse getDoctorAccount(Long doctorId) {

        Doctor doctor = findDoctorById(doctorId);

        User user = doctor.getUser();

        if (user == null) {

            throw new ResourceNotFound(
                    "No user account is linked to doctor ID: " + doctorId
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

    private Doctor findDoctorById(Long id) {

        return dr.findById(id)
                .orElseThrow(() -> new ResourceNotFound(
                        "Doctor not found with ID: " + id
                ));
    }

    private Doctor findDoctorByIdForUpdate(Long id) {

        return dr.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFound(
                        "Doctor not found with ID: " + id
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
            Doctor doctor,
            User user) {

        if (!doctor.getEmail().trim()
                .equalsIgnoreCase(user.getEmail().trim())) {

            throw new BusinessRuleException(
                    "Doctor email and user account email must match"
            );
        }

        if (!doctor.getMobile().trim()
                .equals(user.getMobile().trim())) {

            throw new BusinessRuleException(
                    "Doctor mobile number and user account mobile number must match"
            );
        }
    }

    private void validateLinkedDoctorContact(
            Doctor doctor,
            DoctorRequest request) {

        if (doctor.getUser() == null) {
            return;
        }

        if (!doctor.getEmail().trim()
                .equalsIgnoreCase(request.getEmail().trim())) {

            throw new BusinessRuleException(
                    "Email of a linked doctor profile cannot be changed directly"
            );
        }

        if (!doctor.getMobile().trim()
                .equals(request.getMobile().trim())) {

            throw new BusinessRuleException(
                    "Mobile number of a linked doctor profile cannot be changed directly"
            );
        }
    }

    private void validateDuplicates(DoctorRequest request, Long id) {

        dr.findByDoctorcode(request.getDoctorcode())
                .filter(doctor -> !doctor.getId().equals(id))
                .ifPresent(doctor -> {
                    throw new DuplicateResourceException(
                            "Doctor code already exists"
                    );
                });

        dr.findByEmail(request.getEmail())
                .filter(doctor -> !doctor.getId().equals(id))
                .ifPresent(doctor -> {
                    throw new DuplicateResourceException(
                            "Doctor email already exists"
                    );
                });

        dr.findByMobile(request.getMobile())
                .filter(doctor -> !doctor.getId().equals(id))
                .ifPresent(doctor -> {
                    throw new DuplicateResourceException(
                            "Doctor mobile number already exists"
                    );
                });

        dr.findByRegistrationnumber(request.getRegistrationnumber())
                .filter(doctor -> !doctor.getId().equals(id))
                .ifPresent(doctor -> {
                    throw new DuplicateResourceException(
                            "Medical registration number already exists"
                    );
                });
    }

    private void validateAvailability(Doctor doctor) {

        if (doctor.getDoctorstatus() != doctorstatus.ACTIVE) {

            doctor.setAvailable(false);
        }
    }

    private void validateHeadDoctorStatus(
            Long doctorId,
            doctorstatus requestedStatus) {

        if (requestedStatus != doctorstatus.ACTIVE) {

            departmentRepository.findByHeadDoctor_Id(doctorId)
                    .ifPresent(department -> {
                        throw new BusinessRuleException(
                                "Doctor is the head of "
                                        + department.getDepartmentname()
                                        + ". Remove or replace the department head before changing doctor status"
                        );
                    });
        }
    }
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'RECEPTIONIST', 'PATIENT')")
    public List<DoctorDirectoryResponse> getDirectory() {
        return dr.findByAvailableTrueAndDoctorstatus(doctorstatus.ACTIVE).stream()
                .filter(d -> d.getDepartment() == null || d.getDepartment().getStatus() == departmentstatus.ACTIVE)
                .map(d -> new DoctorDirectoryResponse(d.getId(), d.getFirstname(), d.getLastname(), d.getSpecialization(), d.getQualification(), d.getExperience(), d.getConsultationfee(), d.getDepartment() == null ? null : d.getDepartment().getId(), d.getDepartment() == null ? null : d.getDepartment().getDepartmentname()))
                .toList();
    }
}
