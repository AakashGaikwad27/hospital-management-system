package com.healthmanagement.hospitalmanagement.repository;

import com.healthmanagement.hospitalmanagement.entity.Invoice;
import com.healthmanagement.hospitalmanagement.Enum.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.*;
import jakarta.persistence.LockModeType;
import java.util.*;
import java.time.LocalDateTime;
import java.math.BigDecimal;

public interface InvoiceRepository extends JpaRepository<Invoice,Long> {
 boolean existsByAppointment_IdAndStatusNot(Long appointmentId, InvoiceStatus status);
 Page<Invoice> findByAppointment_Patient_IdAndStatusNotIn(Long patientId, Collection<InvoiceStatus> statuses, Pageable pageable);
 Page<Invoice> findByAppointment_Patient_IdAndStatus(Long patientId, InvoiceStatus status, Pageable pageable);
 Page<Invoice> findByStatus(InvoiceStatus status, Pageable pageable);
 @Query("select coalesce(sum(i.balanceAmount),0) from Invoice i where i.status in :statuses") BigDecimal sumOutstanding(@Param("statuses") Collection<InvoiceStatus> statuses);
 long countByIssuedAtGreaterThanEqualAndIssuedAtLessThan(LocalDateTime from, LocalDateTime to);
 @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select x from Invoice x where x.id=:id") Optional<Invoice> findByIdForUpdate(@Param("id") Long id);
}
