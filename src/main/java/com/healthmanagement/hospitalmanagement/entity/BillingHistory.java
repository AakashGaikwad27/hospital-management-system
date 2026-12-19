package com.healthmanagement.hospitalmanagement.entity;

import com.healthmanagement.hospitalmanagement.Enum.*;
import jakarta.persistence.*;
import lombok.*;
import java.time.*;
import java.math.BigDecimal;
import java.util.*;

@Entity
@Table(name="billing_history")
@Getter @Setter @NoArgsConstructor
public class BillingHistory {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="invoice_id",nullable=false,updatable=false) private Invoice invoice;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="actor_id",nullable=false,updatable=false) private User actor;
 @Enumerated(EnumType.STRING) @Column(name="action",nullable=false,length=24) private BillingAction action;
 @Column(name="reason",nullable=true,length=500) private String reason;
 @Lob @Column(name="previous_snapshot",nullable=true,columnDefinition="LONGTEXT") private String previousSnapshot;
 @Lob @Column(name="new_snapshot",nullable=false,columnDefinition="LONGTEXT") private String newSnapshot;
 @Column(name="created_at",nullable=false,updatable=false) private LocalDateTime createdAt;
 @PrePersist void create(){ createdAt=LocalDateTime.now(ZoneId.of("Asia/Kolkata")); }
}
