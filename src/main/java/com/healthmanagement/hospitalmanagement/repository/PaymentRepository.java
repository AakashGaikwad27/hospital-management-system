package com.healthmanagement.hospitalmanagement.repository;

import com.healthmanagement.hospitalmanagement.entity.Payment;
import com.healthmanagement.hospitalmanagement.Enum.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.*;
import jakarta.persistence.LockModeType;
import java.util.*;
import java.time.LocalDateTime;
import java.math.BigDecimal;

public interface PaymentRepository extends JpaRepository<Payment,Long> {
 Optional<Payment> findByIdempotencyKey(String idempotencyKey);
 Page<Payment> findByInvoice_Id(Long invoiceId, Pageable pageable);
 @Query("select coalesce(sum(p.amount),0) from Payment p where p.createdAt >= :from and p.createdAt < :to") BigDecimal sumRecorded(@Param("from") LocalDateTime from,@Param("to") LocalDateTime to);
 @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select x from Payment x where x.id=:id") Optional<Payment> findByIdForUpdate(@Param("id") Long id);
}
