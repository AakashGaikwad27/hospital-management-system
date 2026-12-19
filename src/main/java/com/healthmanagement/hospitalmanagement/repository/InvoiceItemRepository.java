package com.healthmanagement.hospitalmanagement.repository;

import com.healthmanagement.hospitalmanagement.entity.InvoiceItem;
import com.healthmanagement.hospitalmanagement.Enum.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.*;
import jakarta.persistence.LockModeType;
import java.util.*;
import java.time.LocalDateTime;
import java.math.BigDecimal;

public interface InvoiceItemRepository extends JpaRepository<InvoiceItem,Long> {
 List<InvoiceItem> findByInvoice_IdOrderByIdAsc(Long invoiceId);
}
