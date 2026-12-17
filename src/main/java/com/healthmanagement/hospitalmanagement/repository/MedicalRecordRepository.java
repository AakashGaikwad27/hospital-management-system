package com.healthmanagement.hospitalmanagement.repository;

import com.healthmanagement.hospitalmanagement.entity.MedicalRecord;
import com.healthmanagement.hospitalmanagement.Enum.MedicalRecordStatus;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.*;
import jakarta.persistence.LockModeType;
import java.util.Optional;
public interface MedicalRecordRepository extends JpaRepository<MedicalRecord,Long> {
    Optional<MedicalRecord> findByAppointment_Id(Long appointmentId);
    boolean existsByAppointment_Id(Long appointmentId);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select m from MedicalRecord m where m.id=:id")
    Optional<MedicalRecord> findByIdForUpdate(@Param("id") Long id);
    Page<MedicalRecord> findByAppointment_Doctor_Id(Long doctorId, Pageable pageable);
    Page<MedicalRecord> findByAppointment_Patient_IdAndStatus(Long patientId, MedicalRecordStatus status, Pageable pageable);
    long countByStatus(MedicalRecordStatus status);
    long countByAppointment_Doctor_IdAndStatus(Long doctorId, MedicalRecordStatus status);
}
