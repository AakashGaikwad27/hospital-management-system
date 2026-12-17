package com.healthmanagement.hospitalmanagement.entity;

import com.healthmanagement.hospitalmanagement.Enum.*;
import jakarta.persistence.*;
import lombok.*;
import java.time.*;
import java.math.BigDecimal;
@Entity
@Table(name="medical_records")
@Getter @Setter @NoArgsConstructor
public class MedicalRecord {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false,unique=true,length=40) private String reference;
    @OneToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="appointment_id",nullable=false,unique=true) private Appointment appointment;
    @Enumerated(EnumType.STRING) @Column(nullable=false,length=20) private MedicalRecordStatus status=MedicalRecordStatus.DRAFT;
    @Column(name="symptoms",length=2000) private String symptoms;
    @Column(name="diagnosis",length=2000) private String diagnosis;
    @Column(name="allergies",length=1000) private String allergies;
    @Column(name="treatment_plan",length=2000) private String treatmentPlan;
    @Column(name="clinical_notes",length=4000) private String clinicalNotes;
    @Column(name="systolic") private Integer systolic;
    @Column(name="diastolic") private Integer diastolic;
    @Column(name="heart_rate") private Integer heartRate;
    @Column(name="temperature",precision=5,scale=2) private BigDecimal temperature;
    @Column(name="oxygen_saturation") private Integer oxygenSaturation;
    @Column(name="height_cm",precision=6,scale=2) private BigDecimal heightCm;
    @Column(name="weight_kg",precision=6,scale=2) private BigDecimal weightKg;
    @Column(name="follow_up_date") private LocalDate followUpDate;
    @Column(precision=9,scale=2) private BigDecimal bmi;
    @Column(name="created_at",nullable=false,updatable=false) private LocalDateTime createdAt;
    @Column(name="updated_at",nullable=false) private LocalDateTime updatedAt;
    @Column(name="finalized_at") private LocalDateTime finalizedAt;
    @Version @Column(nullable=false) private long version;
    @PrePersist void create(){ createdAt=LocalDateTime.now(ZoneId.of("Asia/Kolkata")); updatedAt=createdAt; }
    @PreUpdate void update(){ updatedAt=LocalDateTime.now(ZoneId.of("Asia/Kolkata")); }
}
