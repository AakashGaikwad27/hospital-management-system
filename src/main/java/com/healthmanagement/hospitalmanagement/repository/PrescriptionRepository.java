package com.healthmanagement.hospitalmanagement.repository;

import com.healthmanagement.hospitalmanagement.entity.*;
import com.healthmanagement.hospitalmanagement.Enum.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.*;
import jakarta.persistence.LockModeType;
import java.util.*;
public interface PrescriptionRepository extends JpaRepository<Prescription,Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Prescription p where p.id=:id")
    Optional<Prescription> findByIdForUpdate(@Param("id") Long id);
    boolean existsByMedicalRecord_IdAndStatusIn(Long medicalRecordId, Collection<PrescriptionStatus> statuses);
    Page<Prescription> findByMedicalRecord_Appointment_Doctor_Id(Long doctorId, Pageable pageable);
    Page<Prescription> findByMedicalRecord_Appointment_Patient_IdAndStatusIn(Long patientId, Collection<PrescriptionStatus> statuses, Pageable pageable);
    long countByStatus(PrescriptionStatus status);
    long countByMedicalRecord_Appointment_Doctor_IdAndStatus(Long doctorId, PrescriptionStatus status);
}
