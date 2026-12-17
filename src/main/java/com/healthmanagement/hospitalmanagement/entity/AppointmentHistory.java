package com.healthmanagement.hospitalmanagement.entity;

import com.healthmanagement.hospitalmanagement.Enum.*;
import jakarta.persistence.*;
import lombok.*;
import java.time.*;
@Entity
@Table(name="appointment_history")
@Getter @Setter @NoArgsConstructor
public class AppointmentHistory {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="appointment_id",nullable=false) private Appointment appointment;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="actor_id",nullable=false) private User actor;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=20) private AppointmentAction action;
 @Enumerated(EnumType.STRING) @Column(name="old_status",length=20) private AppointmentStatus oldStatus;
 @Enumerated(EnumType.STRING) @Column(name="new_status",nullable=false,length=20) private AppointmentStatus newStatus;
 @Column(name="old_date") private LocalDate oldDate;
 @Column(name="old_start") private LocalTime oldStart;
 @Column(name="old_end") private LocalTime oldEnd;
 @Column(name="new_date",nullable=false) private LocalDate newDate;
 @Column(name="new_start",nullable=false) private LocalTime newStart;
 @Column(name="new_end",nullable=false) private LocalTime newEnd;
 @Column(length=500) private String reason;
 @Column(name="created_at",nullable=false,updatable=false) private LocalDateTime createdAt;
 @PrePersist void create(){ createdAt=LocalDateTime.now(ZoneId.of("Asia/Kolkata")); }
}
