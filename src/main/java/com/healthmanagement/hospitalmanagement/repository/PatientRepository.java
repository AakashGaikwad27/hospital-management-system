package com.healthmanagement.hospitalmanagement.repository;

import com.healthmanagement.hospitalmanagement.entity.Patient;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PatientRepository extends JpaRepository<Patient, Long> {

    Optional<Patient> findByPatientcode(String patientcode);

    Optional<Patient> findByEmail(String email);

    Optional<Patient> findByMobile(Long mobile);

    Optional<Patient> findByAadhar(Long aadhar);

    Optional<Patient> findByUser_Id(Long userId);

    boolean existsByUser_Id(Long userId);

    List<Patient> findByUserIsNull();

    List<Patient> findByUserIsNotNull();

    long countByUserIsNotNull();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Patient p WHERE p.id = :id")
    Optional<Patient> findByIdForUpdate(@Param("id") Long id);
}