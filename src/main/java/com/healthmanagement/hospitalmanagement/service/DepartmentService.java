package com.healthmanagement.hospitalmanagement.service;

import com.healthmanagement.hospitalmanagement.Enum.departmentstatus;
import com.healthmanagement.hospitalmanagement.Enum.doctorstatus;
import com.healthmanagement.hospitalmanagement.Exception.BusinessRuleException;
import com.healthmanagement.hospitalmanagement.Exception.DuplicateResourceException;
import com.healthmanagement.hospitalmanagement.Exception.ResourceNotFound;
import com.healthmanagement.hospitalmanagement.dto.DepartmentMapper;
import com.healthmanagement.hospitalmanagement.dto.DepartmentRequest;
import com.healthmanagement.hospitalmanagement.dto.DepartmentResponse;
import com.healthmanagement.hospitalmanagement.dto.DepartmentDirectoryResponse;
import com.healthmanagement.hospitalmanagement.dto.DoctorMapper;
import com.healthmanagement.hospitalmanagement.dto.DoctorResponse;
import com.healthmanagement.hospitalmanagement.entity.Department;
import com.healthmanagement.hospitalmanagement.entity.Doctor;
import com.healthmanagement.hospitalmanagement.repository.DepartmentRepository;
import com.healthmanagement.hospitalmanagement.repository.DoctorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@PreAuthorize("hasRole('ADMIN')")
public class DepartmentService {

    private final DepartmentRepository dr;
    private final DepartmentMapper dm;
    private final DoctorRepository doctorRepository;
    private final DoctorMapper doctorMapper;

    @Transactional
    public DepartmentResponse add(DepartmentRequest request) {

        normalizeRequest(request);
        validateDuplicates(request, null);

        Department department = dm.toEntity(request);

        return dm.toResponse(dr.save(department));
    }

    public List<DepartmentResponse> getall() {

        return dr.findAll()
                .stream()
                .map(dm::toResponse)
                .toList();
    }

    public DepartmentResponse getid(Long id) {

        return dm.toResponse(findDepartmentById(id));
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public DepartmentResponse update(DepartmentRequest request, Long id) {

        Department department = findDepartmentByIdForUpdate(id);

        normalizeRequest(request);
        validateDuplicates(request, id);

        if (request.getStatus() != departmentstatus.ACTIVE
                && department.getHeadDoctor() != null) {

            throw new BusinessRuleException(
                    "Remove the department head before changing department status"
            );
        }

        dm.updateDepartmentFromRequest(request, department);

        return dm.toResponse(dr.save(department));
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public String delete(Long id) {

        Department department = findDepartmentByIdForUpdate(id);

        if (department.getHeadDoctor() != null) {

            throw new BusinessRuleException(
                    "Remove the department head before deactivating the department"
            );
        }

        department.setStatus(departmentstatus.INACTIVE);

        dr.save(department);

        return "Department deactivated successfully";
    }

    public List<DepartmentResponse> searchByName(String name) {

        return dr.findByDepartmentnameContainingIgnoreCase(name.trim())
                .stream()
                .map(dm::toResponse)
                .toList();
    }

    public List<DepartmentResponse> searchByLocation(String location) {

        return dr.findByLocationContainingIgnoreCase(location.trim())
                .stream()
                .map(dm::toResponse)
                .toList();
    }

    public List<DepartmentResponse> getByStatus(departmentstatus status) {

        return dr.findByStatus(status)
                .stream()
                .map(dm::toResponse)
                .toList();
    }

    public List<DepartmentResponse> getActiveDepartments() {

        return dr.findByStatus(departmentstatus.ACTIVE)
                .stream()
                .map(dm::toResponse)
                .toList();
    }

    public List<DepartmentResponse> sortByName() {

        return dr.findAllByOrderByDepartmentnameAsc()
                .stream()
                .map(dm::toResponse)
                .toList();
    }

    public Map<String, Long> getStatistics() {

        Map<String, Long> statistics = new LinkedHashMap<>();

        statistics.put("totalDepartments", dr.count());

        statistics.put(
                "activeDepartments",
                dr.countByStatus(departmentstatus.ACTIVE)
        );

        statistics.put(
                "inactiveDepartments",
                dr.countByStatus(departmentstatus.INACTIVE)
        );

        statistics.put(
                "underMaintenanceDepartments",
                dr.countByStatus(departmentstatus.UNDER_MAINTENANCE)
        );

        statistics.put(
                "closedDepartments",
                dr.countByStatus(departmentstatus.CLOSED)
        );

        statistics.put(
                "departmentsWithHead",
                dr.countByHeadDoctorIsNotNull()
        );

        statistics.put(
                "departmentsWithoutHead",
                dr.countByHeadDoctorIsNull()
        );

        return statistics;
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public DoctorResponse assignDoctor(Long departmentId, Long doctorId) {

        Doctor doctor = findDoctorByIdForUpdate(doctorId);

        Department department = findDepartmentByIdForUpdate(departmentId);

        if (department.getStatus() != departmentstatus.ACTIVE) {

            throw new BusinessRuleException(
                    "Doctors can only be assigned to active departments"
            );
        }

        if (doctor.getDoctorstatus() != doctorstatus.ACTIVE) {

            throw new BusinessRuleException(
                    "Only active doctors can be assigned to departments"
            );
        }

        dr.findByHeadDoctor_Id(doctorId)
                .filter(existingDepartment ->
                        !existingDepartment.getId().equals(departmentId))
                .ifPresent(existingDepartment -> {
                    throw new BusinessRuleException(
                            "Remove the doctor from the HOD position before transferring"
                    );
                });

        doctor.setDepartment(department);

        return doctorMapper.toResponse(
                doctorRepository.save(doctor)
        );
    }

    public List<DoctorResponse> getDepartmentDoctors(Long departmentId) {

        findDepartmentById(departmentId);

        return doctorRepository.findByDepartment_Id(departmentId)
                .stream()
                .map(doctorMapper::toResponse)
                .toList();
    }

    public List<DoctorResponse> getUnassignedDoctors() {

        return doctorRepository.findByDepartmentIsNull()
                .stream()
                .map(doctorMapper::toResponse)
                .toList();
    }

    public Map<String, Long> getDepartmentStatistics(Long departmentId) {

        Department department = findDepartmentById(departmentId);

        Map<String, Long> statistics = new LinkedHashMap<>();

        statistics.put(
                "totalDoctors",
                doctorRepository.countByDepartment_Id(departmentId)
        );

        statistics.put(
                "activeDoctors",
                doctorRepository.countByDepartment_IdAndDoctorstatus(
                        departmentId, doctorstatus.ACTIVE
                )
        );

        statistics.put(
                "inactiveDoctors",
                doctorRepository.countByDepartment_IdAndDoctorstatus(
                        departmentId, doctorstatus.INACTIVE
                )
        );

        statistics.put(
                "onLeaveDoctors",
                doctorRepository.countByDepartment_IdAndDoctorstatus(
                        departmentId, doctorstatus.ONLEAVE
                )
        );

        statistics.put(
                "suspendedDoctors",
                doctorRepository.countByDepartment_IdAndDoctorstatus(
                        departmentId, doctorstatus.SUSPENDED
                )
        );

        statistics.put(
                "retiredDoctors",
                doctorRepository.countByDepartment_IdAndDoctorstatus(
                        departmentId, doctorstatus.RETIRED
                )
        );

        statistics.put(
                "availableDoctors",
                department.getStatus() == departmentstatus.ACTIVE
                        ? doctorRepository
                        .countByDepartment_IdAndAvailableTrueAndDoctorstatus(
                                departmentId, doctorstatus.ACTIVE
                        )
                        : 0L
        );

        statistics.put(
                "hasDepartmentHead",
                department.getHeadDoctor() != null ? 1L : 0L
        );

        return statistics;
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public DepartmentResponse assignHead(Long departmentId, Long doctorId) {

        Doctor doctor = findDoctorByIdForUpdate(doctorId);

        Department department = findDepartmentByIdForUpdate(departmentId);

        if (department.getStatus() != departmentstatus.ACTIVE) {

            throw new BusinessRuleException(
                    "Only active departments can have a department head"
            );
        }

        if (doctor.getDoctorstatus() != doctorstatus.ACTIVE) {

            throw new BusinessRuleException(
                    "Only active doctors can become department head"
            );
        }

        if (doctor.getDepartment() == null
                || !doctor.getDepartment().getId().equals(departmentId)) {

            throw new BusinessRuleException(
                    "Doctor must belong to the same department"
            );
        }

        dr.findByHeadDoctor_Id(doctorId)
                .filter(existingDepartment ->
                        !existingDepartment.getId().equals(departmentId))
                .ifPresent(existingDepartment -> {
                    throw new BusinessRuleException(
                            "Doctor is already heading another department"
                    );
                });

        department.setHeadDoctor(doctor);

        return dm.toResponse(dr.save(department));
    }

    public DoctorResponse getHead(Long departmentId) {

        Department department = findDepartmentById(departmentId);

        if (department.getHeadDoctor() == null) {

            throw new ResourceNotFound(
                    "No department head assigned to department ID: "
                            + departmentId
            );
        }

        return doctorMapper.toResponse(department.getHeadDoctor());
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public DepartmentResponse removeHead(Long departmentId) {

        Department department = findDepartmentByIdForUpdate(departmentId);

        department.setHeadDoctor(null);

        return dm.toResponse(dr.save(department));
    }

    public List<DepartmentResponse> getDepartmentsWithoutHead() {

        return dr.findByHeadDoctorIsNull()
                .stream()
                .map(dm::toResponse)
                .toList();
    }

    public List<DepartmentResponse> getDepartmentsWithHead() {

        return dr.findByHeadDoctorIsNotNull()
                .stream()
                .map(dm::toResponse)
                .toList();
    }

    private Department findDepartmentById(Long id) {

        return dr.findById(id)
                .orElseThrow(() -> new ResourceNotFound(
                        "Department not found with ID: " + id
                ));
    }

    private Department findDepartmentByIdForUpdate(Long id) {

        return dr.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFound(
                        "Department not found with ID: " + id
                ));
    }

    private Doctor findDoctorByIdForUpdate(Long id) {

        return doctorRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFound(
                        "Doctor not found with ID: " + id
                ));
    }

    private void validateDuplicates(DepartmentRequest request, Long id) {

        dr.findByDepartmentcodeIgnoreCase(request.getDepartmentcode())
                .filter(department -> !department.getId().equals(id))
                .ifPresent(department -> {
                    throw new DuplicateResourceException(
                            "Department code already exists"
                    );
                });

        dr.findByDepartmentnameIgnoreCase(request.getDepartmentname())
                .filter(department -> !department.getId().equals(id))
                .ifPresent(department -> {
                    throw new DuplicateResourceException(
                            "Department name already exists"
                    );
                });

        dr.findByEmailIgnoreCase(request.getEmail())
                .filter(department -> !department.getId().equals(id))
                .ifPresent(department -> {
                    throw new DuplicateResourceException(
                            "Department email already exists"
                    );
                });
    }

    private void normalizeRequest(DepartmentRequest request) {

        request.setDepartmentcode(request.getDepartmentcode().trim());
        request.setDepartmentname(request.getDepartmentname().trim());
        request.setEmail(request.getEmail().trim());
        request.setLocation(request.getLocation().trim());
        request.setContactnumber(request.getContactnumber().trim());

        if (request.getDescription() != null) {
            request.setDescription(request.getDescription().trim());
        }
    }
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'RECEPTIONIST', 'PATIENT')")
    public List<DepartmentDirectoryResponse> getDirectory() {
        return dr.findByStatus(departmentstatus.ACTIVE).stream()
                .map(d -> new DepartmentDirectoryResponse(d.getId(), d.getDepartmentname(), d.getDescription(), d.getLocation()))
                .toList();
    }
}
