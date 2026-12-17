package com.healthmanagement.hospitalmanagement.repository;

import com.healthmanagement.hospitalmanagement.Enum.doctorstatus;
import com.healthmanagement.hospitalmanagement.entity.Doctor;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DoctorRepository extends JpaRepository<Doctor, Long> {

    Optional<Doctor> findByDoctorcode(String doctorcode);

    Optional<Doctor> findByEmail(String email);

    Optional<Doctor> findByMobile(String mobile);

    Optional<Doctor> findByRegistrationnumber(String registrationnumber);

    List<Doctor> findBySpecializationIgnoreCase(String specialization);

    List<Doctor> findByDoctorstatus(doctorstatus status);

    List<Doctor> findByAvailableTrueAndDoctorstatus(doctorstatus status);

    List<Doctor> findByFirstnameContainingIgnoreCaseOrLastnameContainingIgnoreCase(
            String firstname, String lastname
    );

    List<Doctor> findByExperienceGreaterThanEqual(Integer experience);

    List<Doctor> findAllByOrderByExperienceDesc();

    List<Doctor> findAllByOrderByConsultationfeeAsc();

    List<Doctor> findByDepartment_Id(Long departmentId);

    List<Doctor> findByDepartmentIsNull();

    long countByDepartment_Id(Long departmentId);

    long countByDepartment_IdAndDoctorstatus(
            Long departmentId,
            doctorstatus status
    );

    long countByDepartment_IdAndAvailableTrueAndDoctorstatus(
            Long departmentId,
            doctorstatus status
    );

    Optional<Doctor> findByUser_Id(Long userId);

    boolean existsByUser_Id(Long userId);

    List<Doctor> findByUserIsNull();

    List<Doctor> findByUserIsNotNull();

    long countByUserIsNotNull();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT d FROM Doctor d WHERE d.id = :id")
    Optional<Doctor> findByIdForUpdate(@Param("id") Long id);
}