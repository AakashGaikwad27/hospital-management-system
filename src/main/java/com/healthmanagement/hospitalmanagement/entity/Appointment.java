package com.healthmanagement.hospitalmanagement.entity;

import com.healthmanagement.hospitalmanagement.Enum.*;
import jakarta.persistence.*;
import lombok.*;
import java.time.*;
import java.math.BigDecimal;
@Entity
@Table(name="appointments")
@Getter @Setter @NoArgsConstructor
public class Appointment {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false,unique=true,length=40) private String reference;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="doctor_id",nullable=false) private Doctor doctor;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="patient_id",nullable=false) private Patient patient;
 @Column(name="appointment_date",nullable=false) private LocalDate appointmentDate;
 @Column(name="start_time",nullable=false) private LocalTime startTime;
 @Column(name="end_time",nullable=false) private LocalTime endTime;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=20) private AppointmentStatus status=AppointmentStatus.PENDING;
 @Column(name="consultation_fee",nullable=false,precision=10,scale=2) private BigDecimal consultationFee;
 @Column(length=500) private String reason;
 @Column(name="created_at",nullable=false,updatable=false) private LocalDateTime createdAt;
 @Column(name="updated_at",nullable=false) private LocalDateTime updatedAt;
 @Version @Column(nullable=false) private long version;
 @PrePersist void create(){ createdAt=LocalDateTime.now(ZoneId.of("Asia/Kolkata")); updatedAt=createdAt; }
 @PreUpdate void update(){ updatedAt=LocalDateTime.now(ZoneId.of("Asia/Kolkata")); }
}
