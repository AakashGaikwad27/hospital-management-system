package com.healthmanagement.hospitalmanagement.repository;

import com.healthmanagement.hospitalmanagement.entity.Patient;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PatientRepository extends JpaRepository<Patient,Long> {

    Optional<Patient> findByPatientcode(String patientcode);
    Optional<Patient> findByEmail(String email);
    Optional<Patient> findByMobile(Long mobile);
    Optional<Patient> findByAadhar(Long aadhar);

}
