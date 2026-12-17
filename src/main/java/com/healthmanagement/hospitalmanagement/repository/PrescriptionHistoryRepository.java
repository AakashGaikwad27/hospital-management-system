package com.healthmanagement.hospitalmanagement.repository;

import com.healthmanagement.hospitalmanagement.entity.*;
import com.healthmanagement.hospitalmanagement.Enum.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.*;
import jakarta.persistence.LockModeType;
import java.util.*;
public interface PrescriptionHistoryRepository extends JpaRepository<PrescriptionHistory,Long> {
    Page<PrescriptionHistory> findByPrescription_IdOrderByCreatedAtAscIdAsc(Long prescriptionId, Pageable pageable);
}
