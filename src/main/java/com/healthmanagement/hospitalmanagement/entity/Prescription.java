package com.healthmanagement.hospitalmanagement.entity;

import com.healthmanagement.hospitalmanagement.Enum.*;
import jakarta.persistence.*;
import lombok.*;
import java.time.*;
import java.util.*;
@Entity
@Table(name="prescriptions")
@Getter @Setter @NoArgsConstructor
public class Prescription {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false,unique=true,length=40) private String reference;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="medical_record_id",nullable=false,updatable=false) private MedicalRecord medicalRecord;
    @Enumerated(EnumType.STRING) @Column(nullable=false,length=20) private PrescriptionStatus status=PrescriptionStatus.DRAFT;
    @Column(length=2000) private String instructions;
    @Column(name="issued_at") private LocalDateTime issuedAt;
    @Column(name="cancelled_at") private LocalDateTime cancelledAt;
    @Column(name="cancellation_reason",length=500) private String cancellationReason;
    @OneToMany(mappedBy="prescription",cascade=CascadeType.ALL,orphanRemoval=true) @OrderBy("id ASC") private List<PrescriptionItem> items=new ArrayList<>();
    @Column(name="created_at",nullable=false,updatable=false) private LocalDateTime createdAt;
    @Column(name="updated_at",nullable=false) private LocalDateTime updatedAt;
    @Version @Column(nullable=false) private long version;
    @PrePersist void create(){ createdAt=LocalDateTime.now(ZoneId.of("Asia/Kolkata")); updatedAt=createdAt; }
    @PreUpdate void update(){ updatedAt=LocalDateTime.now(ZoneId.of("Asia/Kolkata")); }
}
