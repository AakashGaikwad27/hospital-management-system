package com.healthmanagement.hospitalmanagement.repository;

import com.healthmanagement.hospitalmanagement.entity.BillingHistory;
import com.healthmanagement.hospitalmanagement.Enum.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.*;
import jakarta.persistence.LockModeType;
import java.util.*;
import java.time.LocalDateTime;
import java.math.BigDecimal;

public interface BillingHistoryRepository extends JpaRepository<BillingHistory,Long> {
 Page<BillingHistory> findByInvoice_IdOrderByCreatedAtAscIdAsc(Long invoiceId, Pageable pageable);
}
