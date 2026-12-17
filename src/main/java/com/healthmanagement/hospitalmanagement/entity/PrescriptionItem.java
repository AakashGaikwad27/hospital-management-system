package com.healthmanagement.hospitalmanagement.entity;

import com.healthmanagement.hospitalmanagement.Enum.*;
import jakarta.persistence.*;
import lombok.*;
import java.time.*;
import java.util.*;
@Entity
@Table(name="prescription_items")
@Getter @Setter @NoArgsConstructor
public class PrescriptionItem {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="prescription_id",nullable=false) private Prescription prescription;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="medicine_id",nullable=false) private Medicine medicine;
    @Column(name="medicine_name",nullable=false,length=150) private String medicineName;
    @Column(name="generic_name",nullable=false,length=150) private String genericName;
    @Column(nullable=false,length=80) private String strength;
    @Enumerated(EnumType.STRING) @Column(nullable=false,length=20) private MedicineForm form;
    @Column(nullable=false,length=100) private String dosage;
    @Column(nullable=false,length=100) private String frequency;
    @Column(nullable=false,length=80) private String route;
    @Column(name="duration_days",nullable=false) private int durationDays;
    @Column(length=500) private String instructions;
}
