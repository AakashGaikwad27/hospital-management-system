package com.healthmanagement.hospitalmanagement.entity;

import com.healthmanagement.hospitalmanagement.Enum.*;
import jakarta.persistence.*;
import lombok.*;
import java.time.*;
import java.math.BigDecimal;
import java.util.*;

@Entity
@Table(name="payments")
@Getter @Setter @NoArgsConstructor
public class Payment {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="reference",nullable=false,length=40,unique=true,updatable=false) private String reference;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="invoice_id",nullable=false,updatable=false) private Invoice invoice;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="recorded_by_id",nullable=false,updatable=false) private User recordedBy;
 @Enumerated(EnumType.STRING) @Column(name="method",nullable=false,length=24) private PaymentMethod method;
 @Enumerated(EnumType.STRING) @Column(name="status",nullable=false,length=24) private PaymentStatus status=PaymentStatus.RECORDED;
 @Column(name="amount",nullable=false,precision=14,scale=2) private BigDecimal amount=BigDecimal.ZERO.setScale(2);
 @Column(name="refunded_amount",nullable=false,precision=14,scale=2) private BigDecimal refundedAmount=BigDecimal.ZERO.setScale(2);
 @Column(name="external_reference",nullable=true,length=100) private String externalReference;
 @Column(name="idempotency_key",nullable=false,length=80,unique=true,updatable=false) private String idempotencyKey;
 @Column(name="created_at",nullable=false,updatable=false) private LocalDateTime createdAt;
 @Version @Column(name="version",nullable=false) private long version;
 @PrePersist void create(){ createdAt=LocalDateTime.now(ZoneId.of("Asia/Kolkata")); }
}
