package com.healthmanagement.hospitalmanagement.entity;

import com.healthmanagement.hospitalmanagement.Enum.*;
import jakarta.persistence.*;
import lombok.*;
import java.time.*;
import java.math.BigDecimal;
@Entity
@Table(name="medical_record_amendments")
@Getter @Setter @NoArgsConstructor
public class MedicalRecordAmendment {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="medical_record_id",nullable=false,updatable=false) private MedicalRecord medicalRecord;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="actor_id",nullable=false,updatable=false) private User actor;
    @Enumerated(EnumType.STRING) @Column(nullable=false,length=20,updatable=false) private MedicalRecordAction action;
    @Column(length=500,updatable=false) private String reason;
    @Lob @Column(name="previous_snapshot",columnDefinition="LONGTEXT",updatable=false) private String previousSnapshot;
    @Lob @Column(name="new_snapshot",columnDefinition="LONGTEXT",nullable=false,updatable=false) private String newSnapshot;
    @Column(name="created_at",nullable=false,updatable=false) private LocalDateTime createdAt;
    @PrePersist void create(){ createdAt=LocalDateTime.now(ZoneId.of("Asia/Kolkata")); }
}
