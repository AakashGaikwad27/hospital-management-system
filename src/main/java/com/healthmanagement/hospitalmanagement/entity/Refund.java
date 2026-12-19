package com.healthmanagement.hospitalmanagement.entity;

import com.healthmanagement.hospitalmanagement.Enum.*;
import jakarta.persistence.*;
import lombok.*;
import java.time.*;
import java.math.BigDecimal;
import java.util.*;

@Entity
@Table(name="refunds")
@Getter @Setter @NoArgsConstructor
public class Refund {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="reference",nullable=false,length=40,unique=true,updatable=false) private String reference;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="payment_id",nullable=false,updatable=false) private Payment payment;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="recorded_by_id",nullable=false,updatable=false) private User recordedBy;
 @Enumerated(EnumType.STRING) @Column(name="status",nullable=false,length=24) private RefundStatus status=RefundStatus.RECORDED;
 @Column(name="amount",nullable=false,precision=14,scale=2) private BigDecimal amount=BigDecimal.ZERO.setScale(2);
 @Column(name="reason",nullable=false,length=500) private String reason;
 @Column(name="external_reference",nullable=true,length=100) private String externalReference;
 @Column(name="idempotency_key",nullable=false,length=80,unique=true,updatable=false) private String idempotencyKey;
 @Column(name="created_at",nullable=false,updatable=false) private LocalDateTime createdAt;
 @PrePersist void create(){ createdAt=LocalDateTime.now(ZoneId.of("Asia/Kolkata")); }
}
