package com.healthmanagement.hospitalmanagement.repository;

import com.healthmanagement.hospitalmanagement.entity.Refund;
import com.healthmanagement.hospitalmanagement.Enum.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.*;
import jakarta.persistence.LockModeType;
import java.util.*;
import java.time.LocalDateTime;
import java.math.BigDecimal;

public interface RefundRepository extends JpaRepository<Refund,Long> {
 Optional<Refund> findByIdempotencyKey(String idempotencyKey);
 Page<Refund> findByPayment_Id(Long paymentId, Pageable pageable);
 @Query("select coalesce(sum(r.amount),0) from Refund r where r.createdAt >= :from and r.createdAt < :to") BigDecimal sumRecorded(@Param("from") LocalDateTime from,@Param("to") LocalDateTime to);
}
