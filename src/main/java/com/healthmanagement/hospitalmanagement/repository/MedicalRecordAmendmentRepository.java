package com.healthmanagement.hospitalmanagement.repository;

import com.healthmanagement.hospitalmanagement.entity.MedicalRecordAmendment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.*;
public interface MedicalRecordAmendmentRepository extends JpaRepository<MedicalRecordAmendment,Long> {
    Page<MedicalRecordAmendment> findByMedicalRecord_IdOrderByCreatedAtAscIdAsc(Long medicalRecordId, Pageable pageable);
}
