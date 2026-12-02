package com.healthmanagement.hospitalmanagement.service;

import com.healthmanagement.hospitalmanagement.Enum.doctorstatus;
import com.healthmanagement.hospitalmanagement.Exception.BusinessRuleException;
import com.healthmanagement.hospitalmanagement.Exception.DuplicateResourceException;
import com.healthmanagement.hospitalmanagement.Exception.ResourceNotFound;
import com.healthmanagement.hospitalmanagement.dto.DoctorMapper;
import com.healthmanagement.hospitalmanagement.dto.DoctorRequest;
import com.healthmanagement.hospitalmanagement.dto.DoctorResponse;
import com.healthmanagement.hospitalmanagement.entity.Doctor;
import com.healthmanagement.hospitalmanagement.repository.DepartmentRepository;
import com.healthmanagement.hospitalmanagement.repository.DoctorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DoctorService {

    private final DoctorRepository dr;
    private final DoctorMapper dm;
    private final DepartmentRepository departmentRepository;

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

    @Transactional
    public DoctorResponse update(DoctorRequest request, Long id) {

        Doctor doctor = findDoctorById(id);

        validateDuplicates(request, id);

        validateHeadDoctorStatus(id, request.getDoctorstatus());

        dm.updateDoctorFromRequest(request, doctor);

        validateAvailability(doctor);

        return dm.toResponse(dr.save(doctor));
    }

    @Transactional
    public String delete(Long id) {

        Doctor doctor = findDoctorById(id);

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
                                == com.healthmanagement.hospitalmanagement.Enum.departmentstatus.ACTIVE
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

    private Doctor findDoctorById(Long id) {

        return dr.findById(id)
                .orElseThrow(() -> new ResourceNotFound(
                        "Doctor not found with ID: " + id
                ));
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
}