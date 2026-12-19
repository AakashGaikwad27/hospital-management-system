package com.healthmanagement.hospitalmanagement.entity;

import com.healthmanagement.hospitalmanagement.Enum.*;
import jakarta.persistence.*;
import lombok.*;
import java.time.*;
import java.math.BigDecimal;
import java.util.*;

@Entity
@Table(name="invoices")
@Getter @Setter @NoArgsConstructor
public class Invoice {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="reference",nullable=false,length=40,unique=true,updatable=false) private String reference;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="appointment_id",nullable=false,updatable=false) private Appointment appointment;
 @Enumerated(EnumType.STRING) @Column(name="status",nullable=false,length=24) private InvoiceStatus status=InvoiceStatus.DRAFT;
 @Column(name="subtotal",nullable=false,precision=14,scale=2) private BigDecimal subtotal=BigDecimal.ZERO.setScale(2);
 @Column(name="discount_amount",nullable=false,precision=14,scale=2) private BigDecimal discountAmount=BigDecimal.ZERO.setScale(2);
 @Column(name="tax_rate",nullable=false,precision=14,scale=2) private BigDecimal taxRate=BigDecimal.ZERO.setScale(2);
 @Column(name="tax_amount",nullable=false,precision=14,scale=2) private BigDecimal taxAmount=BigDecimal.ZERO.setScale(2);
 @Column(name="total_amount",nullable=false,precision=14,scale=2) private BigDecimal totalAmount=BigDecimal.ZERO.setScale(2);
 @Column(name="paid_amount",nullable=false,precision=14,scale=2) private BigDecimal paidAmount=BigDecimal.ZERO.setScale(2);
 @Column(name="refunded_amount",nullable=false,precision=14,scale=2) private BigDecimal refundedAmount=BigDecimal.ZERO.setScale(2);
 @Column(name="balance_amount",nullable=false,precision=14,scale=2) private BigDecimal balanceAmount=BigDecimal.ZERO.setScale(2);
 @Column(name="currency",nullable=false,length=3) private String currency="INR";
 @Column(name="issued_at",nullable=true) private LocalDateTime issuedAt;
 @Column(name="cancelled_at",nullable=true) private LocalDateTime cancelledAt;
 @Column(name="cancellation_reason",nullable=true,length=500) private String cancellationReason;
 @Column(name="created_at",nullable=false,updatable=false) private LocalDateTime createdAt;
 @Column(name="updated_at",nullable=false) private LocalDateTime updatedAt;
 @Version @Column(name="version",nullable=false) private long version;
 @OneToMany(mappedBy="invoice",cascade=CascadeType.ALL,orphanRemoval=true) @OrderBy("id ASC") private List<InvoiceItem> items=new ArrayList<>();
 @PrePersist void create(){ createdAt=LocalDateTime.now(ZoneId.of("Asia/Kolkata")); updatedAt=createdAt; }
 @PreUpdate void update(){ updatedAt=LocalDateTime.now(ZoneId.of("Asia/Kolkata")); }
}
